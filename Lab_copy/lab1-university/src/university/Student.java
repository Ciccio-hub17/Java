package university;

public class Student {
    private String name;
    private String last;
    private int ID;

    private int MAX_COURSES = 25;

    private Course[] attendingCourses = new Course [MAX_COURSES];
    private int lastCourse = -1;

    private int [] marks = new int[MAX_COURSES];
    private int lastMark = -1;

    float points;

    public Student (String name, String last, int ID){
        this.ID = ID;
        this.last = last;
        this.name = name;
    }

    public String getName (){
        return name;
    }

    public String getLast (){
        return last;
    }

    public String getStudent (){
        return ID + " " + name + " " + last;
    }

    public void setCourse (Course course){
        lastCourse++;
        attendingCourses[lastCourse] = course;
    }

    public String getCourses (){
        StringBuilder combination = new StringBuilder();
        for (int i = 0; i <= lastCourse; i++){
            combination.append(attendingCourses[i].getCourse()).append("\n");
        }
        return combination.toString();
    }

    public void addMark (int mark){
        lastMark++;
        marks[lastMark] = mark;
    }

    public float computeAVG (){
        if (lastMark == -1){
            return -1;
        }
        int sum = 0;
        for (int i = 0; i <= lastMark; i++){
            sum += marks[i];
        }
        return sum/(float)(lastMark+1);
    }

    public void computePoints (){
        float avg1 = computeAVG();

        float bonus = ((float) (lastMark+1) / (float) (lastCourse + 1)) * 10;

        points = avg1+ bonus;
    }

    public float getPoints(){
        return points;
    }
}
