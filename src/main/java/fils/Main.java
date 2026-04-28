package fils;

import fils.database.DatabaseInitializer;
import fils.model.Topic;
import fils.model.User;
import fils.model.UserRole;
import fils.service.ApplicationService;
import fils.service.AuthService;
import fils.service.TopicService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private final AuthService authService = new AuthService();
    private final TopicService topicService = new TopicService();
    private final ApplicationService applicationService = new ApplicationService();

    private Stage primaryStage;
    private User currentUser;

    @Override
    public void start(Stage stage) {
        DatabaseInitializer.initializeDatabase();
        this.primaryStage = stage;

        primaryStage.setTitle("FILS Memo App");
        primaryStage.setScene(buildAuthScene());
        primaryStage.show();
    }

    private Scene buildAuthScene() {
        TabPane tabPane = new TabPane();

        Tab loginTab = new Tab("Connexion", buildLoginPane());
        loginTab.setClosable(false);

        Tab registerTab = new Tab("Inscription", buildRegisterPane());
        registerTab.setClosable(false);

        Tab resetTab = new Tab("Reset mot de passe", buildResetPane());
        resetTab.setClosable(false);

        tabPane.getTabs().addAll(loginTab, registerTab, resetTab);

        BorderPane root = new BorderPane(tabPane);
        root.setPadding(new Insets(20));

        return new Scene(root, 800, 550);
    }

    private Pane buildLoginPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        Label title = new Label("Connexion");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");

        Label messageLabel = new Label();

        Button loginButton = new Button("Se connecter");
        loginButton.setOnAction(e -> {
            try {
                User user = authService.login(emailField.getText(), passwordField.getText());
                currentUser = user;
                messageLabel.setText("Connexion réussie.");
                primaryStage.setScene(buildDashboardScene(user));
            } catch (Exception ex) {
                messageLabel.setText(ex.getMessage());
            }
        });

        box.getChildren().addAll(title, emailField, passwordField, loginButton, messageLabel);
        return box;
    }

    private Pane buildRegisterPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        Label title = new Label("Inscription");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Prénom");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Nom");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");

        ComboBox<UserRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.STUDENT, UserRole.PROFESSOR, UserRole.ADMIN);
        roleCombo.setPromptText("Choisir un rôle");

        Label messageLabel = new Label();

        Button registerButton = new Button("Créer un compte");
        registerButton.setOnAction(e -> {
            try {
                User user = new User(
                        firstNameField.getText(),
                        lastNameField.getText(),
                        emailField.getText(),
                        passwordField.getText(),
                        roleCombo.getValue()
                );

                authService.register(user);
                messageLabel.setText("Compte créé avec succès.");

                firstNameField.clear();
                lastNameField.clear();
                emailField.clear();
                passwordField.clear();
                roleCombo.setValue(null);

            } catch (Exception ex) {
                messageLabel.setText(ex.getMessage());
            }
        });

        box.getChildren().addAll(
                title,
                firstNameField,
                lastNameField,
                emailField,
                passwordField,
                roleCombo,
                registerButton,
                messageLabel
        );

        return box;
    }

    private Pane buildResetPane() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));

        Label title = new Label("Récupération / Reset mot de passe");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Nouveau mot de passe");

        Label messageLabel = new Label();

        Button resetButton = new Button("Mettre à jour");
        resetButton.setOnAction(e -> {
            try {
                authService.resetPassword(emailField.getText(), newPasswordField.getText());
                messageLabel.setText("Mot de passe mis à jour.");
                emailField.clear();
                newPasswordField.clear();
            } catch (Exception ex) {
                messageLabel.setText(ex.getMessage());
            }
        });

        box.getChildren().addAll(title, emailField, newPasswordField, resetButton, messageLabel);
        return box;
    }

    private Scene buildDashboardScene(User user) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Dashboard - " + user.getRole());

        Button logoutButton = new Button("Se déconnecter");
        logoutButton.setOnAction(e -> {
            currentUser = null;
            primaryStage.setScene(buildAuthScene());
        });

        root.getChildren().add(title);

        if (user.getRole() == UserRole.PROFESSOR) {
            buildProfessorDashboard(root, user);
        }

        if (user.getRole() == UserRole.STUDENT) {
            buildStudentDashboard(root, user);
        }

        if (user.getRole() == UserRole.ADMIN) {
            Label info = new Label("Espace administrateur");
            Label adminMessage = new Label("La gestion détaillée des utilisateurs et des sujets sera ajoutée ensuite.");
            root.getChildren().addAll(info, adminMessage);
        }

        root.getChildren().add(logoutButton);

        return new Scene(new ScrollPane(root), 900, 600);
    }

    private void buildProfessorDashboard(VBox root, User user) {
        Label info = new Label("Créer un sujet de mémoire");

        TextField titleEnField = new TextField();
        titleEnField.setPromptText("Titre EN");

        TextField titleFrField = new TextField();
        titleFrField.setPromptText("Titre FR");

        TextField titleRoField = new TextField();
        titleRoField.setPromptText("Titre RO");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Description");
        descriptionArea.setPrefRowCount(5);

        Label createMessageLabel = new Label();

        Button createTopicButton = new Button("Créer sujet");
        createTopicButton.setOnAction(e -> {
            try {
                Topic topic = new Topic(
                        user.getId(),
                        titleEnField.getText(),
                        titleFrField.getText(),
                        titleRoField.getText(),
                        descriptionArea.getText()
                );

                topicService.createTopic(topic);
                createMessageLabel.setText("Sujet créé avec succès.");

                titleEnField.clear();
                titleFrField.clear();
                titleRoField.clear();
                descriptionArea.clear();

            } catch (Exception ex) {
                createMessageLabel.setText(ex.getMessage());
            }
        });

        Separator sep = new Separator();

        Label applicationsTitle = new Label("Candidatures reçues");
        Button loadApplicationsButton = new Button("Voir candidatures");
        VBox applicationsBox = new VBox(10);

        loadApplicationsButton.setOnAction(ev -> {
            applicationsBox.getChildren().clear();

            for (Topic topic : topicService.getAllTopics()) {
                if (topic.getProfessorId() != user.getId()) {
                    continue;
                }

                VBox topicBlock = new VBox(5);
                topicBlock.setStyle("-fx-border-color: lightgray; -fx-padding: 10;");

                Label topicLabel = new Label(
                        "Sujet ID: " + topic.getId() +
                                " | Statut: " + topic.getStatus()
                );

                topicBlock.getChildren().add(topicLabel);

                for (fils.model.Application app : applicationService.getApplicationsForTopic(topic.getId())) {
                    HBox row = new HBox(10);

                    Label appLabel = new Label("Étudiant ID: " + app.getStudentId() + " | Statut: " + app.getStatus());

                    Button assignButton = new Button("Attribuer");
                    assignButton.setOnAction(e -> {
                        try {
                            topicService.assignStudent(topic.getId(), app.getStudentId());
                            topicLabel.setText("Sujet ID: " + topic.getId() + " | Statut: ASSIGNED");
                        } catch (Exception ex) {
                            topicLabel.setText("Erreur attribution: " + ex.getMessage());
                        }
                    });

                    row.getChildren().addAll(appLabel, assignButton);
                    topicBlock.getChildren().add(row);
                }

                applicationsBox.getChildren().add(topicBlock);
            }
        });

        root.getChildren().addAll(
                info,
                titleEnField,
                titleFrField,
                titleRoField,
                descriptionArea,
                createTopicButton,
                createMessageLabel,
                sep,
                applicationsTitle,
                loadApplicationsButton,
                applicationsBox
        );
    }

    private void buildStudentDashboard(VBox root, User user) {
        Label info = new Label("Consulter les sujets publiés");
        Button loadTopicsButton = new Button("Voir sujets");
        VBox topicsListBox = new VBox(10);

        loadTopicsButton.setOnAction(e -> {
            topicsListBox.getChildren().clear();

            for (Topic topic : topicService.getAllTopics()) {
                HBox row = new HBox(10);

                Label topicLabel = new Label(
                        "Sujet ID: " + topic.getId() +
                                " | Professeur ID: " + topic.getProfessorId() +
                                " | Statut: " + topic.getStatus()
                );

                Button applyButton = new Button("Postuler");
                applyButton.setOnAction(ev -> {
                    try {
                        applicationService.apply(user.getId(), topic.getId());
                        topicLabel.setText("Postulé au sujet " + topic.getId());
                    } catch (Exception ex) {
                        topicLabel.setText("Erreur: déjà postulé ou sujet invalide");
                    }
                });

                row.getChildren().addAll(topicLabel, applyButton);
                topicsListBox.getChildren().add(row);
            }
        });

        root.getChildren().addAll(info, loadTopicsButton, topicsListBox);
    }

    public static void main(String[] args) {
        launch();
    }
}