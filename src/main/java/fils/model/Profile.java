package fils.model;

public class Profile {
    private int id;
    private int userId;
    private String bio;
    private String department;
    private Integer academicYear;

    public Profile() {
    }

    public Profile(int userId, String bio, String department, Integer academicYear) {
        this.userId = userId;
        this.bio = bio;
        this.department = department;
        this.academicYear = academicYear;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getBio() {
        return bio;
    }

    public String getDepartment() {
        return department;
    }

    public Integer getAcademicYear() {
        return academicYear;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setAcademicYear(Integer academicYear) {
        this.academicYear = academicYear;
    }
}