package university;

public class Course {
    private String title;
    private String teacher;
    private int code;

    private int MAX_STUDENTS = 100;

    private Student[] enrolledStudents = new Student[MAX_STUDENTS];
    private int lastStudent = -1;

    private int [] marks = new int[MAX_STUDENTS];
    private int lastMark = -1;

    public Course (String title, String teahcer, int code){
        this.title = title;
        this.teacher = teahcer;
        this.code = code;
    }

    public String getTitle(){
        return title;
    }
    public String getCourse (){
        return code + "," + title + "," + teacher;
    }

    public void enrollStudent (Student student){
        lastStudent++;
        enrolledStudents[lastStudent] = student;
    }
    
    public String getStudents (){
        StringBuilder combination = new StringBuilder();
        for (int i = 0; i <= lastStudent; i++){
            combination.append(enrolledStudents[i].getStudent()).append("\n");
        }
        return combination.toString();
    }

    public void addMark (int mark){
        lastMark++;
        marks[lastMark] = mark;
    }

    public float courseAVG (){
        if (lastMark == -1){
            return -1;
        }
        int sum = 0;
        for (int i = 0; i <= lastMark; i++){
            sum += marks[i];
        }
        return sum/(float)(lastMark+1);
    }
}
