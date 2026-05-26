package fils.model;

public class Topic {

    private int id;
    private int professorId;
    private String titleEn;
    private String titleFr;
    private String titleRo;
    private String description;
    private String status;
    private Integer assignedStudentId;

    public Topic() {
    }

    public Topic(int professorId, String titleEn, String titleFr, String titleRo, String description) {
        this.professorId = professorId;
        this.titleEn = titleEn;
        this.titleFr = titleFr;
        this.titleRo = titleRo;
        this.description = description;
        this.status = "PENDING";
    }

    public int getId() {
        return id;
    }

    public int getProfessorId() {
        return professorId;
    }

    public String getTitleEn() {
        return titleEn;
    }

    public String getTitleFr() {
        return titleFr;
    }

    public String getTitleRo() {
        return titleRo;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public Integer getAssignedStudentId() {
        return assignedStudentId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setProfessorId(int professorId) {
        this.professorId = professorId;
    }

    public void setTitleEn(String titleEn) {
        this.titleEn = titleEn;
    }

    public void setTitleFr(String titleFr) {
        this.titleFr = titleFr;
    }

    public void setTitleRo(String titleRo) {
        this.titleRo = titleRo;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAssignedStudentId(Integer assignedStudentId) {
        this.assignedStudentId = assignedStudentId;
    }
}