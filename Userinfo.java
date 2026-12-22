public class Userinfo {
    public enum UserMode {
        NORMAL,
        STUDENT
    }

    String name;
    String surname;
    String studentNum;
    UserMode mode;

    public Userinfo(String name, String surname, String studentNum, UserMode mode) {
        this.name = name;
        this.surname = surname;
        this.studentNum = studentNum;
        this.mode = mode;
    }

    public boolean isStudent() {
        return mode == UserMode.STUDENT;
    }
}