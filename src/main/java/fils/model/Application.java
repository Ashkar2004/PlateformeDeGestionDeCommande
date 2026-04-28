package fils.model;

public class Application {

    private int id;
    private int studentId;
    private int topicId;
    private String status;

    public Application() {
    }

    public Application(int studentId, int topicId) {
        this.studentId = studentId;
        this.topicId = topicId;
        this.status = "PENDING";
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getTopicId() {
        return topicId;
    }

    public String getStatus() {
        return status;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}