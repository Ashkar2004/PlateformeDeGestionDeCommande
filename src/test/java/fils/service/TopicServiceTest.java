package fils.service;

import fils.model.Topic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TopicServiceTest {

    @Test
    void createTopicWithoutEnglishTitleShouldThrowException() {

        TopicService topicService = new TopicService();

        Topic topic = new Topic(
                1,
                "",
                "Titre français",
                "Titlu română",
                "Description du sujet"
        );

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> topicService.createTopic(topic)
        );

        assertEquals(
                "Le titre EN est obligatoire.",
                exception.getMessage()
        );
    }

    @Test
    void createTopicWithoutDescriptionShouldThrowException() {

        TopicService topicService = new TopicService();

        Topic topic = new Topic(
                1,
                "English title",
                "Titre français",
                "Titlu română",
                ""
        );

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> topicService.createTopic(topic)
        );

        assertEquals(
                "La description est obligatoire.",
                exception.getMessage()
        );
    }

    @Test
    void assignStudentWithInvalidStudentIdShouldThrowException() {

        TopicService topicService = new TopicService();

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> topicService.assignStudent(1, 0)
        );

        assertEquals(
                "ID étudiant invalide.",
                exception.getMessage()
        );
    }
}