package fils;

import fils.database.DatabaseInitializer;
import fils.model.Profile;
import fils.model.Topic;
import fils.model.User;
import fils.model.UserRole;
import fils.service.ApplicationService;
import fils.service.AuthService;
import fils.service.ProfileService;
import fils.service.SkillService;
import fils.service.TopicService;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class Main extends Application {

    private final AuthService authService = new AuthService();
    private final TopicService topicService = new TopicService();
    private final ApplicationService applicationService = new ApplicationService();
    private final ProfileService profileService = new ProfileService();
    private final SkillService skillService = new SkillService();

    private Stage primaryStage;
    private User currentUser;
    private Button activeSidebarButton = null;

    @Override
    public void start(Stage stage) {
        DatabaseInitializer.initializeDatabase();
        this.primaryStage = stage;
        primaryStage.setTitle("FILS Thesis Portal");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(buildAuthScene());
        primaryStage.show();
    }

    // ─────────────────────────────────────────────
    // STYLE HELPER
    // ─────────────────────────────────────────────

    private void applyStyles(Scene scene) {
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
    }

    // ─────────────────────────────────────────────
    // AUTH SCENE
    // ─────────────────────────────────────────────

    private Scene buildAuthScene() {
        // Left branding panel
        VBox brandPanel = new VBox();
        brandPanel.getStyleClass().add("auth-brand-panel");
        brandPanel.setAlignment(Pos.CENTER);
        brandPanel.setSpacing(20);

        VBox brandContent = new VBox(16);
        brandContent.setAlignment(Pos.CENTER_LEFT);
        brandContent.setMaxWidth(340);

        try {
            ImageView logoView = new ImageView(new Image(getClass().getResourceAsStream("/logo.png")));
            logoView.setFitWidth(64);
            logoView.setFitHeight(64);
            logoView.setPreserveRatio(true);
            // Make logo circular
            Circle clip = new Circle(32, 32, 32);
            logoView.setClip(clip);
            brandContent.getChildren().add(logoView);
        } catch (Exception ignored) {
            Label fallbackLogo = new Label("FILS");
            fallbackLogo.getStyleClass().add("auth-brand-fallback-logo");
            brandContent.getChildren().add(fallbackLogo);
        }

        Label brandTitle = new Label("FILS Thesis\nPortal");
        brandTitle.getStyleClass().add("auth-brand-title");

        Label brandDesc = new Label("La plateforme académique pour la gestion des sujets de mémoire de licence de la Faculté d'Ingénierie en Langues Étrangères.");
        brandDesc.getStyleClass().add("auth-brand-desc");
        brandDesc.setWrapText(true);

        // Feature bullets
        VBox features = new VBox(10);
        features.getChildren().addAll(
                featureBullet("✦", "Dépôt et validation de sujets"),
                featureBullet("✦", "Candidatures étudiant en un clic"),
                featureBullet("✦", "Recommandations par compétences"),
                featureBullet("✦", "Tableau de bord par rôle")
        );

        brandContent.getChildren().addAll(brandTitle, brandDesc, features);
        brandPanel.getChildren().add(brandContent);

        // Right form panel
        VBox formPanel = new VBox();
        formPanel.getStyleClass().add("auth-form-panel");
        formPanel.setAlignment(Pos.CENTER);

        VBox authCard = new VBox(0);
        authCard.getStyleClass().add("auth-card");
        authCard.setMaxWidth(420);

        // Tab bar
        HBox tabBar = new HBox(0);
        tabBar.getStyleClass().add("auth-tab-bar");

        Button loginTab = new Button("Connexion");
        Button registerTab = new Button("Inscription");
        Button resetTab = new Button("Mot de passe");

        loginTab.getStyleClass().addAll("auth-tab");
        registerTab.getStyleClass().addAll("auth-tab");
        resetTab.getStyleClass().addAll("auth-tab");

        tabBar.getChildren().addAll(loginTab, registerTab, resetTab);

        // Form area
        VBox formArea = new VBox(16);
        formArea.getStyleClass().add("auth-form-area");

        // Switch pane logic
        loginTab.setOnAction(e -> {
            formArea.getChildren().setAll(buildLoginPane(formArea));
            setActiveTab(loginTab, registerTab, resetTab);
        });
        registerTab.setOnAction(e -> {
            formArea.getChildren().setAll(buildRegisterPane(formArea));
            setActiveTab(registerTab, loginTab, resetTab);
        });
        resetTab.setOnAction(e -> {
            formArea.getChildren().setAll(buildResetPane());
            setActiveTab(resetTab, loginTab, registerTab);
        });

        // Default to login
        formArea.getChildren().setAll(buildLoginPane(formArea));
        setActiveTab(loginTab, registerTab, resetTab);

        authCard.getChildren().addAll(tabBar, formArea);
        formPanel.getChildren().add(authCard);

        HBox root = new HBox(brandPanel, formPanel);
        HBox.setHgrow(brandPanel, Priority.ALWAYS);
        HBox.setHgrow(formPanel, Priority.ALWAYS);

        Scene scene = new Scene(root, 1100, 720);
        applyStyles(scene);
        return scene;
    }

    private HBox featureBullet(String icon, String text) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("feature-bullet-icon");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("feature-bullet-text");

        HBox row = new HBox(10, iconLabel, textLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void setActiveTab(Button active, Button... others) {
        active.getStyleClass().removeAll("auth-tab");
        if (!active.getStyleClass().contains("auth-tab-active")) {
            active.getStyleClass().add("auth-tab-active");
        }
        for (Button b : others) {
            b.getStyleClass().removeAll("auth-tab-active");
            if (!b.getStyleClass().contains("auth-tab")) {
                b.getStyleClass().add("auth-tab");
            }
        }
    }

    // ─────────────────────────────────────────────
    // AUTH FORMS
    // ─────────────────────────────────────────────

    private Node buildLoginPane(VBox formArea) {
        VBox box = new VBox(14);

        Label heading = new Label("Bon retour 👋");
        heading.getStyleClass().add("auth-form-heading");

        Label sub = new Label("Connectez-vous à votre compte FILS.");
        sub.getStyleClass().add("auth-form-sub");

        TextField emailField = new TextField();
        emailField.setPromptText("Adresse e-mail");
        emailField.getStyleClass().add("input-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.getStyleClass().add("input-field");

        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("form-message-error");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Button loginButton = new Button("Se connecter →");
        loginButton.getStyleClass().add("primary-button");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        loginButton.setOnAction(e -> {
            try {
                User user = authService.login(emailField.getText(), passwordField.getText());
                currentUser = user;
                transitionToDashboard(user);
            } catch (Exception ex) {
                messageLabel.setText("⚠  " + ex.getMessage());
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
            }
        });

        box.getChildren().addAll(heading, sub, emailField, passwordField, loginButton, messageLabel);
        return box;
    }

    private Node buildRegisterPane(VBox formArea) {
        VBox box = new VBox(12);

        Label heading = new Label("Créer un compte");
        heading.getStyleClass().add("auth-form-heading");

        Label sub = new Label("Rejoignez la plateforme FILS.");
        sub.getStyleClass().add("auth-form-sub");

        HBox nameRow = new HBox(10);
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Prénom");
        firstNameField.getStyleClass().add("input-field");
        HBox.setHgrow(firstNameField, Priority.ALWAYS);

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Nom");
        lastNameField.getStyleClass().add("input-field");
        HBox.setHgrow(lastNameField, Priority.ALWAYS);
        nameRow.getChildren().addAll(firstNameField, lastNameField);

        TextField emailField = new TextField();
        emailField.setPromptText("Adresse e-mail");
        emailField.getStyleClass().add("input-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Mot de passe");
        passwordField.getStyleClass().add("input-field");

        ComboBox<UserRole> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(UserRole.STUDENT, UserRole.PROFESSOR, UserRole.ADMIN);
        roleCombo.setPromptText("Choisir un rôle");
        roleCombo.setMaxWidth(Double.MAX_VALUE);
        roleCombo.getStyleClass().add("input-combo");

        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("form-message-success");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("form-message-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button registerButton = new Button("Créer mon compte →");
        registerButton.getStyleClass().add("primary-button");
        registerButton.setMaxWidth(Double.MAX_VALUE);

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

                messageLabel.setText("✓  Compte créé avec succès. Vous pouvez maintenant vous connecter.");
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
                errorLabel.setVisible(false);
                errorLabel.setManaged(false);

                firstNameField.clear();
                lastNameField.clear();
                emailField.clear();
                passwordField.clear();
                roleCombo.setValue(null);
            } catch (Exception ex) {
                errorLabel.setText("⚠  " + ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                messageLabel.setVisible(false);
                messageLabel.setManaged(false);
            }
        });

        box.getChildren().addAll(heading, sub, nameRow, emailField, passwordField, roleCombo, registerButton, messageLabel, errorLabel);
        return box;
    }

    private Node buildResetPane() {
        VBox box = new VBox(14);

        Label heading = new Label("Réinitialiser le mot de passe");
        heading.getStyleClass().add("auth-form-heading");

        Label sub = new Label("Entrez votre e-mail et votre nouveau mot de passe.");
        sub.getStyleClass().add("auth-form-sub");

        TextField emailField = new TextField();
        emailField.setPromptText("Adresse e-mail");
        emailField.getStyleClass().add("input-field");

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Nouveau mot de passe");
        newPasswordField.getStyleClass().add("input-field");

        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("form-message-success");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("form-message-error");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Button resetButton = new Button("Mettre à jour →");
        resetButton.getStyleClass().add("primary-button");
        resetButton.setMaxWidth(Double.MAX_VALUE);

        resetButton.setOnAction(e -> {
            try {
                authService.resetPassword(emailField.getText(), newPasswordField.getText());
                messageLabel.setText("✓  Mot de passe mis à jour.");
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
                errorLabel.setVisible(false);
                errorLabel.setManaged(false);
                emailField.clear();
                newPasswordField.clear();
            } catch (Exception ex) {
                errorLabel.setText("⚠  " + ex.getMessage());
                errorLabel.setVisible(true);
                errorLabel.setManaged(true);
                messageLabel.setVisible(false);
                messageLabel.setManaged(false);
            }
        });

        box.getChildren().addAll(heading, sub, emailField, newPasswordField, resetButton, messageLabel, errorLabel);
        return box;
    }

    // ─────────────────────────────────────────────
    // DASHBOARD SCENE
    // ─────────────────────────────────────────────

    private void transitionToDashboard(User user) {
        Scene dashScene = buildDashboardScene(user);
        primaryStage.setScene(dashScene);
    }

    private Scene buildDashboardScene(User user) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("dashboard-root");

        VBox contentHolder = new VBox();
        contentHolder.getStyleClass().add("content-holder");

        ScrollPane scrollPane = new ScrollPane(contentHolder);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.getStyleClass().add("main-scroll");

        VBox sidebar = buildSidebar(user, contentHolder);

        root.setLeft(sidebar);
        root.setCenter(scrollPane);

        showHome(contentHolder, user);

        Scene scene = new Scene(root, 1300, 800);
        applyStyles(scene);
        return scene;
    }

    // ─────────────────────────────────────────────
    // SIDEBAR
    // ─────────────────────────────────────────────

    private VBox buildSidebar(User user, VBox contentHolder) {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(240);

        // Logo area
        VBox logoArea = new VBox(6);
        logoArea.getStyleClass().add("sidebar-logo-area");

        HBox logoRow = new HBox(10);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        try {
            ImageView logoView = new ImageView(new Image(getClass().getResourceAsStream("/logo.png")));
            logoView.setFitWidth(36);
            logoView.setFitHeight(36);
            logoView.setPreserveRatio(true);
            Circle clip = new Circle(18, 18, 18);
            logoView.setClip(clip);
            logoRow.getChildren().add(logoView);
        } catch (Exception ignored) {}

        Label appTitle = new Label("FILS Portal");
        appTitle.getStyleClass().add("sidebar-title");
        logoRow.getChildren().add(appTitle);

        logoArea.getChildren().add(logoRow);

        // User chip
        HBox userChip = new HBox(10);
        userChip.getStyleClass().add("sidebar-user-chip");
        userChip.setAlignment(Pos.CENTER_LEFT);

        // Avatar circle with initials
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("sidebar-avatar");
        avatar.setMinSize(34, 34);
        avatar.setMaxSize(34, 34);

        String initials = "";
        if (user.getFirstName() != null && !user.getFirstName().isEmpty())
            initials += user.getFirstName().charAt(0);
        if (user.getLastName() != null && !user.getLastName().isEmpty())
            initials += user.getLastName().charAt(0);

        Label initialsLabel = new Label(initials.toUpperCase());
        initialsLabel.getStyleClass().add("sidebar-avatar-initials");
        avatar.getChildren().add(initialsLabel);

        VBox userInfo = new VBox(2);
        Label userName = new Label(user.getFirstName() + " " + user.getLastName());
        userName.getStyleClass().add("sidebar-user-name");

        Label roleBadge = new Label(user.getRole().toString());
        roleBadge.getStyleClass().addAll("role-badge", "role-badge-" + user.getRole().toString().toLowerCase());

        userInfo.getChildren().addAll(userName, roleBadge);
        userChip.getChildren().addAll(avatar, userInfo);

        // Separator
        Region sep1 = new Region();
        sep1.getStyleClass().add("sidebar-separator");
        sep1.setMinHeight(1);
        sep1.setMaxHeight(1);

        // Nav section
        VBox navSection = new VBox(4);
        navSection.getStyleClass().add("sidebar-nav");

        Label navLabel = new Label("NAVIGATION");
        navLabel.getStyleClass().add("sidebar-section-label");

        Button homeBtn = sidebarNavButton("⌂", "Tableau de bord");
        Button profileBtn = sidebarNavButton("◉", "Mon profil");

        homeBtn.setOnAction(e -> { setActiveSidebarButton(homeBtn); showHome(contentHolder, user); });
        profileBtn.setOnAction(e -> { setActiveSidebarButton(profileBtn); showProfilePage(contentHolder, user); });

        navSection.getChildren().addAll(navLabel, homeBtn, profileBtn);

        // Role-specific nav
        if (user.getRole() == UserRole.STUDENT) {
            Label studentLabel = new Label("ÉTUDIANT");
            studentLabel.getStyleClass().add("sidebar-section-label");

            Button topicsBtn = sidebarNavButton("◈", "Sujets approuvés");
            Button searchBtn = sidebarNavButton("⊕", "Recherche");
            Button recoBtn = sidebarNavButton("★", "Recommandations");

            topicsBtn.setOnAction(e -> { setActiveSidebarButton(topicsBtn); showOpenTopicsPage(contentHolder, user); });
            searchBtn.setOnAction(e -> { setActiveSidebarButton(searchBtn); showSearchPage(contentHolder, user); });
            recoBtn.setOnAction(e -> { setActiveSidebarButton(recoBtn); showRecommendationsPage(contentHolder, user); });

            navSection.getChildren().addAll(studentLabel, topicsBtn, searchBtn, recoBtn);
        }

        if (user.getRole() == UserRole.PROFESSOR) {
            Label profLabel = new Label("PROFESSEUR");
            profLabel.getStyleClass().add("sidebar-section-label");

            Button createBtn = sidebarNavButton("✚", "Créer un sujet");
            Button appsBtn = sidebarNavButton("◷", "Candidatures");

            createBtn.setOnAction(e -> { setActiveSidebarButton(createBtn); showCreateTopicPage(contentHolder, user); });
            appsBtn.setOnAction(e -> { setActiveSidebarButton(appsBtn); showApplicationsPage(contentHolder, user); });

            navSection.getChildren().addAll(profLabel, createBtn, appsBtn);
        }

        if (user.getRole() == UserRole.ADMIN) {
            Label adminLabel = new Label("ADMINISTRATION");
            adminLabel.getStyleClass().add("sidebar-section-label");

            Button pendingBtn = sidebarNavButton("◎", "Sujets en attente");
            pendingBtn.setOnAction(e -> { setActiveSidebarButton(pendingBtn); showAdminPendingTopicsPage(contentHolder); });

            navSection.getChildren().addAll(adminLabel, pendingBtn);
        }

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Logout
        Button logoutBtn = new Button("Déconnexion");
        logoutBtn.getStyleClass().add("sidebar-logout-button");
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            currentUser = null;
            activeSidebarButton = null;
            primaryStage.setScene(buildAuthScene());
        });

        VBox bottomArea = new VBox(8, logoutBtn);
        bottomArea.getStyleClass().add("sidebar-bottom");

        sidebar.getChildren().addAll(logoArea, userChip, sep1, navSection, spacer, bottomArea);
        VBox.setVgrow(sidebar, Priority.ALWAYS);

        // Set home as default active
        setActiveSidebarButton(homeBtn);

        return sidebar;
    }

    private Button sidebarNavButton(String icon, String text) {
        HBox inner = new HBox(10);
        inner.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("sidebar-nav-icon");

        Label textLabel = new Label(text);
        textLabel.getStyleClass().add("sidebar-nav-text");

        inner.getChildren().addAll(iconLabel, textLabel);

        Button btn = new Button();
        btn.setGraphic(inner);
        btn.getStyleClass().add("sidebar-nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private void setActiveSidebarButton(Button button) {
        if (activeSidebarButton != null) {
            activeSidebarButton.getStyleClass().remove("sidebar-nav-button-active");
        }
        activeSidebarButton = button;
        if (!button.getStyleClass().contains("sidebar-nav-button-active")) {
            button.getStyleClass().add("sidebar-nav-button-active");
        }
    }

    // ─────────────────────────────────────────────
    // PAGE HELPERS
    // ─────────────────────────────────────────────

    private void animateIn(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(220), node);
        ft.setFromValue(0);
        ft.setToValue(1);

        TranslateTransition tt = new TranslateTransition(Duration.millis(220), node);
        tt.setFromY(12);
        tt.setToY(0);

        ft.play();
        tt.play();
    }

    private VBox pageContainer(String titleText, String subtitle) {
        VBox container = new VBox(24);
        container.getStyleClass().add("page-container");

        VBox header = new VBox(4);
        Label title = new Label(titleText);
        title.getStyleClass().add("page-title");

        if (subtitle != null && !subtitle.isEmpty()) {
            Label sub = new Label(subtitle);
            sub.getStyleClass().add("page-subtitle");
            header.getChildren().addAll(title, sub);
        } else {
            header.getChildren().add(title);
        }

        container.getChildren().add(header);
        animateIn(container);
        return container;
    }

    private void setContent(VBox contentHolder, VBox page) {
        contentHolder.getChildren().setAll(page);
    }

    // ─────────────────────────────────────────────
    // HOME / DASHBOARD
    // ─────────────────────────────────────────────

    private void showHome(VBox contentHolder, User user) {
        VBox page = pageContainer("Tableau de bord", "Bienvenue, " + user.getFirstName() + " " + user.getLastName() + " !");

        // Stats row
        HBox statsRow = new HBox(16);
        statsRow.getStyleClass().add("stats-row");

        if (user.getRole() == UserRole.STUDENT) {
            statsRow.getChildren().addAll(
                    createStatCard("Sujets disponibles", String.valueOf(topicService.getOpenTopics().size()), "stat-icon-blue", "◈"),
                    createStatCard("Recommandations", String.valueOf(skillService.recommendTopicsForStudent(user.getId()).size()), "stat-icon-purple", "★"),
                    createStatCard("Rôle actuel", "Étudiant", "stat-icon-teal", "◉")
            );
        } else if (user.getRole() == UserRole.PROFESSOR) {
            long myTopics = topicService.getAllTopics().stream()
                    .filter(t -> t.getProfessorId() == user.getId()).count();
            long myPending = topicService.getAllTopics().stream()
                    .filter(t -> t.getProfessorId() == user.getId() && "PENDING".equals(t.getStatus())).count();
            statsRow.getChildren().addAll(
                    createStatCard("Mes sujets", String.valueOf(myTopics), "stat-icon-blue", "◈"),
                    createStatCard("En attente", String.valueOf(myPending), "stat-icon-orange", "◷"),
                    createStatCard("Rôle actuel", "Professeur", "stat-icon-teal", "◉")
            );
        } else if (user.getRole() == UserRole.ADMIN) {
            statsRow.getChildren().addAll(
                    createStatCard("Sujets en attente", String.valueOf(topicService.getPendingTopics().size()), "stat-icon-orange", "◎"),
                    createStatCard("Total sujets", String.valueOf(topicService.getAllTopics().size()), "stat-icon-blue", "◈"),
                    createStatCard("Rôle actuel", "Administrateur", "stat-icon-teal", "◉")
            );
        }

        page.getChildren().add(statsRow);

        // Quick tip card
        VBox tipCard = new VBox(10);
        tipCard.getStyleClass().addAll("card", "tip-card");

        Label tipIcon = new Label("ℹ");
        tipIcon.getStyleClass().add("tip-icon");

        Label tipText = new Label("Utilisez le menu de navigation à gauche pour accéder aux différentes sections de l'application.");
        tipText.getStyleClass().add("tip-text");
        tipText.setWrapText(true);

        HBox tipRow = new HBox(12, tipIcon, tipText);
        tipRow.setAlignment(Pos.CENTER_LEFT);
        tipCard.getChildren().add(tipRow);

        page.getChildren().add(tipCard);

        setContent(contentHolder, page);
    }

    private VBox createStatCard(String title, String value, String iconClass, String icon) {
        VBox card = new VBox(12);
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);

        HBox top = new HBox();
        top.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().addAll("stat-icon", iconClass);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        top.getChildren().addAll(iconLabel, spacer);

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");

        card.getChildren().addAll(top, valueLabel, titleLabel);
        return card;
    }

    // ─────────────────────────────────────────────
    // PROFILE PAGE
    // ─────────────────────────────────────────────

    private void showProfilePage(VBox contentHolder, User user) {
        VBox page = pageContainer("Mon profil", "Gérez vos informations personnelles et compétences.");

        VBox card = new VBox(20);
        card.getStyleClass().add("card");

        Label sectionTitle = new Label("Informations personnelles");
        sectionTitle.getStyleClass().add("card-section-title");

        Profile profile = profileService.getProfile(user.getId());

        // Name row (read-only display)
        HBox nameDisplay = new HBox(12);
        VBox fnBox = labeledField("Prénom", user.getFirstName());
        VBox lnBox = labeledField("Nom", user.getLastName());
        VBox emailBox = labeledField("E-mail", user.getEmail());
        HBox.setHgrow(fnBox, Priority.ALWAYS);
        HBox.setHgrow(lnBox, Priority.ALWAYS);
        HBox.setHgrow(emailBox, Priority.ALWAYS);
        nameDisplay.getChildren().addAll(fnBox, lnBox, emailBox);

        Region divider = new Region();
        divider.getStyleClass().add("form-divider");
        divider.setMinHeight(1);

        Label editTitle = new Label("Modifier le profil");
        editTitle.getStyleClass().add("card-section-title");

        TextArea bioArea = new TextArea(profile.getBio());
        bioArea.setPromptText("Rédigez une courte biographie...");
        bioArea.setPrefRowCount(3);
        bioArea.getStyleClass().add("input-field");
        bioArea.setWrapText(true);

        TextField departmentField = new TextField(profile.getDepartment());
        departmentField.setPromptText("Département (ex: Informatique)");
        departmentField.getStyleClass().add("input-field");

        HBox fieldsRow = new HBox(12);
        HBox.setHgrow(departmentField, Priority.ALWAYS);
        fieldsRow.getChildren().add(departmentField);

        TextField yearField = null;
        TextField studentSkillsField = null;

        if (user.getRole() == UserRole.STUDENT) {
            yearField = new TextField(profile.getAcademicYear() == null ? "" : String.valueOf(profile.getAcademicYear()));
            yearField.setPromptText("Année d'étude (ex: 3)");
            yearField.getStyleClass().add("input-field");
            HBox.setHgrow(yearField, Priority.ALWAYS);
            fieldsRow.getChildren().add(yearField);

            studentSkillsField = new TextField();
            studentSkillsField.setPromptText("Compétences : Java, SQL, JavaFX, Python...");
            studentSkillsField.getStyleClass().add("input-field");
        }

        Label messageLabel = new Label();
        messageLabel.getStyleClass().add("form-message-success");
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Button saveBtn = new Button("Sauvegarder le profil");
        saveBtn.getStyleClass().add("primary-button");

        final TextField finalYearField = yearField;
        final TextField finalSkillsField = studentSkillsField;

        saveBtn.setOnAction(e -> {
            try {
                Integer year = null;
                if (user.getRole() == UserRole.STUDENT && finalYearField != null && !finalYearField.getText().isBlank()) {
                    year = Integer.parseInt(finalYearField.getText());
                }
                Profile updated = new Profile(user.getId(), bioArea.getText(), departmentField.getText(), year);
                profileService.updateProfile(updated);
                if (user.getRole() == UserRole.STUDENT && finalSkillsField != null) {
                    skillService.updateStudentSkills(user.getId(), finalSkillsField.getText());
                }
                messageLabel.setText("✓  Profil mis à jour avec succès.");
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
            } catch (Exception ex) {
                messageLabel.getStyleClass().removeAll("form-message-success");
                messageLabel.getStyleClass().add("form-message-error");
                messageLabel.setText("⚠  " + ex.getMessage());
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
            }
        });

        card.getChildren().addAll(sectionTitle, nameDisplay, divider, editTitle, bioArea, fieldsRow);

        if (user.getRole() == UserRole.STUDENT && studentSkillsField != null) {
            VBox skillsBox = new VBox(6);
            Label skillsLabel = new Label("Compétences");
            skillsLabel.getStyleClass().add("input-label");
            skillsBox.getChildren().addAll(skillsLabel, studentSkillsField);
            card.getChildren().add(skillsBox);
        }

        card.getChildren().addAll(saveBtn, messageLabel);
        page.getChildren().add(card);
        setContent(contentHolder, page);
    }

    private VBox labeledField(String label, String value) {
        VBox box = new VBox(4);
        Label lbl = new Label(label);
        lbl.getStyleClass().add("input-label");
        Label val = new Label(value != null ? value : "—");
        val.getStyleClass().add("read-only-field");
        box.getChildren().addAll(lbl, val);
        return box;
    }

    // ─────────────────────────────────────────────
    // PROFESSOR: CREATE TOPIC
    // ─────────────────────────────────────────────

    private void showCreateTopicPage(VBox contentHolder, User user) {
        VBox page = pageContainer("Créer un sujet", "Soumettez un nouveau sujet de mémoire pour validation.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");

        Label cardTitle = new Label("Nouveau sujet de mémoire");
        cardTitle.getStyleClass().add("card-section-title");

        // Titles row
        HBox titlesRow = new HBox(12);
        TextField titleEnField = new TextField();
        titleEnField.setPromptText("Titre EN");
        titleEnField.getStyleClass().add("input-field");

        TextField titleFrField = new TextField();
        titleFrField.setPromptText("Titre FR");
        titleFrField.getStyleClass().add("input-field");

        TextField titleRoField = new TextField();
        titleRoField.setPromptText("Titre RO");
        titleRoField.getStyleClass().add("input-field");

        HBox.setHgrow(titleEnField, Priority.ALWAYS);
        HBox.setHgrow(titleFrField, Priority.ALWAYS);
        HBox.setHgrow(titleRoField, Priority.ALWAYS);
        titlesRow.getChildren().addAll(titleEnField, titleFrField, titleRoField);

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Décrivez le sujet de mémoire en détail...");
        descriptionArea.setPrefRowCount(5);
        descriptionArea.getStyleClass().add("input-field");
        descriptionArea.setWrapText(true);

        TextField skillsField = new TextField();
        skillsField.setPromptText("Compétences requises : Java, SQL, Machine Learning...");
        skillsField.getStyleClass().add("input-field");

        Label messageLabel = new Label();
        messageLabel.setVisible(false);
        messageLabel.setManaged(false);

        Button createBtn = new Button("Soumettre le sujet →");
        createBtn.getStyleClass().add("primary-button");

        createBtn.setOnAction(e -> {
            try {
                Topic topic = new Topic(user.getId(), titleEnField.getText(), titleFrField.getText(), titleRoField.getText(), descriptionArea.getText());
                int topicId = topicService.createTopic(topic);
                skillService.addSkillsToTopic(topicId, skillsField.getText());

                messageLabel.getStyleClass().removeAll("form-message-error");
                if (!messageLabel.getStyleClass().contains("form-message-success"))
                    messageLabel.getStyleClass().add("form-message-success");
                messageLabel.setText("✓  Sujet soumis. En attente de validation par l'administrateur.");
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);

                titleEnField.clear(); titleFrField.clear(); titleRoField.clear();
                descriptionArea.clear(); skillsField.clear();
            } catch (Exception ex) {
                messageLabel.getStyleClass().removeAll("form-message-success");
                if (!messageLabel.getStyleClass().contains("form-message-error"))
                    messageLabel.getStyleClass().add("form-message-error");
                messageLabel.setText("⚠  " + ex.getMessage());
                messageLabel.setVisible(true);
                messageLabel.setManaged(true);
            }
        });

        card.getChildren().addAll(cardTitle, titlesRow, descriptionArea, skillsField, createBtn, messageLabel);
        page.getChildren().add(card);
        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // PROFESSOR: APPLICATIONS
    // ─────────────────────────────────────────────

    private void showApplicationsPage(VBox contentHolder, User user) {
        VBox page = pageContainer("Candidatures reçues", "Gérez les candidatures pour vos sujets de mémoire.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");

        Button refreshBtn = new Button("↻  Actualiser les candidatures");
        refreshBtn.getStyleClass().add("secondary-button");

        VBox applicationsBox = new VBox(12);

        refreshBtn.setOnAction(ev -> {
            applicationsBox.getChildren().clear();
            boolean anyFound = false;

            for (Topic topic : topicService.getAllTopics()) {
                if (topic.getProfessorId() != user.getId()) continue;

                java.util.List<fils.model.Application> apps = applicationService.getApplicationsForTopic(topic.getId());
                if (apps.isEmpty()) continue;

                anyFound = true;

                VBox topicBlock = new VBox(12);
                topicBlock.getStyleClass().add("topic-block");

                HBox topicHeader = new HBox(10);
                topicHeader.setAlignment(Pos.CENTER_LEFT);
                topicHeader.getStyleClass().add("topic-block-header");

                Label topicTitle = new Label(topic.getTitleEn());
                topicTitle.getStyleClass().add("topic-block-title");
                HBox.setHgrow(topicTitle, Priority.ALWAYS);

                Label statusBadge = createStatusBadge(topic.getStatus());
                topicHeader.getChildren().addAll(topicTitle, statusBadge);

                topicBlock.getChildren().add(topicHeader);

                for (fils.model.Application app : apps) {
                    HBox appRow = new HBox(12);
                    appRow.getStyleClass().add("application-row");
                    appRow.setAlignment(Pos.CENTER_LEFT);

                    Label studentLabel = new Label("Étudiant ID : " + app.getStudentId());
                    studentLabel.getStyleClass().add("application-label");
                    HBox.setHgrow(studentLabel, Priority.ALWAYS);

                    Label appStatus = new Label(app.getStatus());
                    appStatus.getStyleClass().add("app-status-label");

                    Button assignBtn = new Button("Attribuer");
                    assignBtn.getStyleClass().add("success-button");
                    assignBtn.setDisable(!"OPEN".equals(topic.getStatus()));

                    assignBtn.setOnAction(e -> {
                        try {
                            topicService.assignStudent(topic.getId(), app.getStudentId());
                            statusBadge.setText("ASSIGNED");
                            statusBadge.getStyleClass().removeAll("badge-open", "badge-pending", "badge-rejected");
                            statusBadge.getStyleClass().add("badge-assigned");
                            assignBtn.setDisable(true);
                        } catch (Exception ex) {
                            studentLabel.setText("Erreur : " + ex.getMessage());
                        }
                    });

                    appRow.getChildren().addAll(studentLabel, appStatus, assignBtn);
                    topicBlock.getChildren().add(appRow);
                }

                applicationsBox.getChildren().add(topicBlock);
            }

            if (!anyFound) {
                Label empty = new Label("Aucune candidature reçue pour vos sujets.");
                empty.getStyleClass().add("empty-state-label");
                applicationsBox.getChildren().add(empty);
            }
        });

        card.getChildren().addAll(refreshBtn, applicationsBox);
        page.getChildren().add(card);
        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // STUDENT: OPEN TOPICS
    // ─────────────────────────────────────────────

    private void showOpenTopicsPage(VBox contentHolder, User user) {
        VBox page = pageContainer("Sujets approuvés", "Parcourez et postulez aux sujets de mémoire disponibles.");

        java.util.List<Topic> topics = topicService.getOpenTopics();

        if (topics.isEmpty()) {
            VBox emptyState = emptyStateBox("Aucun sujet disponible", "Revenez plus tard, aucun sujet n'est approuvé pour le moment.");
            page.getChildren().add(emptyState);
        } else {
            for (Topic topic : topics) {
                page.getChildren().add(createStudentTopicCard(user, topic));
            }
        }

        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // STUDENT: SEARCH
    // ─────────────────────────────────────────────

    private void showSearchPage(VBox contentHolder, User user) {
        VBox page = pageContainer("Recherche par compétence", "Trouvez des sujets correspondant à vos compétences.");

        VBox searchCard = new VBox(14);
        searchCard.getStyleClass().add("card");

        HBox searchRow = new HBox(10);
        TextField searchField = new TextField();
        searchField.setPromptText("Entrez une compétence : Java, SQL, IA...");
        searchField.getStyleClass().add("input-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button searchBtn = new Button("Rechercher");
        searchBtn.getStyleClass().add("primary-button");
        searchCard.getChildren().addAll(searchRow);
        searchRow.getChildren().addAll(searchField, searchBtn);

        VBox resultsBox = new VBox(12);

        searchBtn.setOnAction(e -> {
            resultsBox.getChildren().clear();
            try {
                java.util.List<Topic> results = skillService.searchTopicsBySkill(searchField.getText());
                if (results.isEmpty()) {
                    resultsBox.getChildren().add(emptyStateBox("Aucun résultat", "Aucun sujet trouvé pour la compétence « " + searchField.getText() + " »."));
                } else {
                    for (Topic topic : results) {
                        resultsBox.getChildren().add(createStudentTopicCard(user, topic));
                    }
                }
            } catch (Exception ex) {
                Label err = new Label("⚠  " + ex.getMessage());
                err.getStyleClass().add("form-message-error");
                resultsBox.getChildren().add(err);
            }
        });

        page.getChildren().add(searchCard);
        page.getChildren().add(resultsBox);
        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // STUDENT: RECOMMENDATIONS
    // ─────────────────────────────────────────────

    private void showRecommendationsPage(VBox contentHolder, User user) {
        VBox page = pageContainer("Recommandations", "Sujets sélectionnés selon vos compétences.");

        java.util.List<Topic> reco = skillService.recommendTopicsForStudent(user.getId());

        if (reco.isEmpty()) {
            VBox tip = new VBox(10);
            tip.getStyleClass().addAll("card", "tip-card");
            Label tipText = new Label("Aucune recommandation disponible. Ajoutez vos compétences dans votre profil pour recevoir des suggestions personnalisées.");
            tipText.getStyleClass().add("tip-text");
            tipText.setWrapText(true);
            tip.getChildren().add(tipText);
            page.getChildren().add(tip);
        } else {
            for (Topic topic : reco) {
                page.getChildren().add(createStudentTopicCard(user, topic));
            }
        }

        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // STUDENT TOPIC CARD
    // ─────────────────────────────────────────────

    private VBox createStudentTopicCard(User user, Topic topic) {
        VBox card = new VBox(12);
        card.getStyleClass().add("topic-card");

        // Header row
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        // Language switcher
        ComboBox<String> langCombo = new ComboBox<>();
        langCombo.getItems().addAll("EN", "FR", "RO");
        langCombo.setValue("EN");
        langCombo.getStyleClass().add("lang-combo");
        langCombo.setPrefWidth(70);

        Label titleLabel = new Label(topic.getTitleEn());
        titleLabel.getStyleClass().add("topic-card-title");
        titleLabel.setWrapText(true);
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Label statusBadge = createStatusBadge(topic.getStatus());

        headerRow.getChildren().addAll(langCombo, titleLabel, statusBadge);

        // Update title on language switch
        langCombo.setOnAction(e -> {
            switch (langCombo.getValue()) {
                case "FR" -> titleLabel.setText(topic.getTitleFr());
                case "RO" -> titleLabel.setText(topic.getTitleRo());
                default -> titleLabel.setText(topic.getTitleEn());
            }
        });

        // Description
        Label description = new Label(topic.getDescription());
        description.setWrapText(true);
        description.getStyleClass().add("topic-card-description");

        // Footer row
        HBox footerRow = new HBox(10);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button applyBtn = new Button("Postuler →");
        applyBtn.getStyleClass().add("primary-button");
        applyBtn.setDisable(!"OPEN".equals(topic.getStatus()));

        applyBtn.setOnAction(ev -> {
            try {
                applicationService.apply(user.getId(), topic.getId());
                applyBtn.setText("Candidature envoyée ✓");
                applyBtn.setDisable(true);
                applyBtn.getStyleClass().removeAll("primary-button");
                applyBtn.getStyleClass().add("success-button");
            } catch (Exception ex) {
                applyBtn.setText("Déjà postulé");
                applyBtn.setDisable(true);
            }
        });

        footerRow.getChildren().addAll(spacer, applyBtn);

        card.getChildren().addAll(headerRow, description, footerRow);
        return card;
    }

    // ─────────────────────────────────────────────
    // ADMIN: PENDING TOPICS
    // ─────────────────────────────────────────────

    private void showAdminPendingTopicsPage(VBox contentHolder) {
        VBox page = pageContainer("Validation des sujets", "Approuvez ou refusez les sujets soumis par les professeurs.");

        VBox card = new VBox(16);
        card.getStyleClass().add("card");

        Button refreshBtn = new Button("↻  Actualiser la liste");
        refreshBtn.getStyleClass().add("secondary-button");

        VBox pendingBox = new VBox(12);

        refreshBtn.setOnAction(e -> {
            pendingBox.getChildren().clear();
            java.util.List<Topic> pending = topicService.getPendingTopics();

            if (pending.isEmpty()) {
                Label empty = new Label("✓  Aucun sujet en attente de validation.");
                empty.getStyleClass().add("empty-state-label");
                pendingBox.getChildren().add(empty);
                return;
            }

            for (Topic topic : pending) {
                VBox topicCard = new VBox(12);
                topicCard.getStyleClass().add("topic-block");

                HBox topicHeader = new HBox(10);
                topicHeader.setAlignment(Pos.CENTER_LEFT);
                topicHeader.getStyleClass().add("topic-block-header");

                VBox topicInfo = new VBox(4);
                Label topicTitle = new Label(topic.getTitleEn());
                topicTitle.getStyleClass().add("topic-block-title");

                Label metaLabel = new Label("Sujet #" + topic.getId() + "  ·  Professeur ID : " + topic.getProfessorId());
                metaLabel.getStyleClass().add("topic-meta-label");

                topicInfo.getChildren().addAll(topicTitle, metaLabel);
                HBox.setHgrow(topicInfo, Priority.ALWAYS);

                Label statusBadge = createStatusBadge(topic.getStatus());

                topicHeader.getChildren().addAll(topicInfo, statusBadge);

                Label description = new Label(topic.getDescription());
                description.setWrapText(true);
                description.getStyleClass().add("topic-card-description");

                Button approveBtn = new Button("✓  Approuver");
                approveBtn.getStyleClass().add("success-button");

                Button rejectBtn = new Button("✕  Refuser");
                rejectBtn.getStyleClass().add("danger-button");

                approveBtn.setOnAction(ev -> {
                    topicService.approveTopic(topic.getId());
                    statusBadge.setText("OPEN");
                    statusBadge.getStyleClass().removeAll("badge-pending", "badge-rejected", "badge-assigned");
                    statusBadge.getStyleClass().add("badge-open");
                    approveBtn.setDisable(true);
                    rejectBtn.setDisable(true);
                });

                rejectBtn.setOnAction(ev -> {
                    topicService.rejectTopic(topic.getId());
                    statusBadge.setText("REJECTED");
                    statusBadge.getStyleClass().removeAll("badge-pending", "badge-open", "badge-assigned");
                    statusBadge.getStyleClass().add("badge-rejected");
                    approveBtn.setDisable(true);
                    rejectBtn.setDisable(true);
                });

                HBox actions = new HBox(10, approveBtn, rejectBtn);
                actions.setAlignment(Pos.CENTER_LEFT);

                topicCard.getChildren().addAll(topicHeader, description, actions);
                pendingBox.getChildren().add(topicCard);
            }
        });

        card.getChildren().addAll(refreshBtn, pendingBox);
        page.getChildren().add(card);
        setContent(contentHolder, page);
    }

    // ─────────────────────────────────────────────
    // SHARED COMPONENTS
    // ─────────────────────────────────────────────

    private Label createStatusBadge(String status) {
        Label badge = new Label(status != null ? status : "PENDING");
        badge.getStyleClass().add("status-badge");
        badge.getStyleClass().add(getBadgeClass(status));
        return badge;
    }

    private String getBadgeClass(String status) {
        if (status == null) return "badge-pending";
        return switch (status) {
            case "OPEN"     -> "badge-open";
            case "ASSIGNED" -> "badge-assigned";
            case "REJECTED" -> "badge-rejected";
            default         -> "badge-pending";
        };
    }

    private VBox emptyStateBox(String title, String message) {
        VBox box = new VBox(8);
        box.getStyleClass().add("empty-state");
        box.setAlignment(Pos.CENTER);

        Label titleLbl = new Label(title);
        titleLbl.getStyleClass().add("empty-state-title");

        Label msgLbl = new Label(message);
        msgLbl.getStyleClass().add("empty-state-label");
        msgLbl.setWrapText(true);

        box.getChildren().addAll(titleLbl, msgLbl);
        return box;
    }

    public static void main(String[] args) {
        launch();
    }
}
