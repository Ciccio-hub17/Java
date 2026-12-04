package university;
import java.util.logging.Logger;

/**
 * This class represents a university education system.
 * 
 * It manages students and courses.
 *
 */
public class University {
	private String name;
	private String firstRec;
	private String lastRec;

	private int MAX_STUDENTS = 1000;
	private int MAX_COURSES = 50;
	private int ID_NUMBER = 10000;
	private int ID_COURSE = 10;

	private Student[] students = new Student[MAX_STUDENTS];
	private int lastIndex = ID_NUMBER - 1;

	private Course[] courses = new Course [MAX_COURSES];
	private int lastCourse = ID_COURSE - 1;

// R1
	/**
	 * Constructor
	 * @param name name of the university
	 */
	public University(String name){
		// Example of logging
		// logger.info("Creating extended university object");
		this.name = name;
	}
	
	/**
	 * Getter for the name of the university
	 * 
	 * @return name of university
	 */
	public String getName(){
		return this.name;
	}
	
	/**
	 * Defines the rector for the university
	 * 
	 * @param first first name of the rector
	 * @param last	last name of the rector
	 */
	public void setRector(String first, String last){
		firstRec = first;
		lastRec = last;
	}
	
	/**
	 * Retrieves the rector of the university with the format "First Last"
	 * 
	 * @return name of the rector
	 */
	public String getRector(){
		return firstRec + " " + lastRec;
	}
	
// R2
	/**
	 * Enrol a student in the university
	 * The university assigns ID numbers 
	 * progressively from number 10000.
	 * 
	 * @param first first name of the student
	 * @param last last name of the student
	 * 
	 * @return unique ID of the newly enrolled student
	 */
	public int enroll(String first, String last){
		if (this.lastIndex == MAX_STUDENTS-1+ID_NUMBER){
			IO.println("University is full, student can't be added");
			return -1;
		}
		
		this.lastIndex++;
		students[this.lastIndex-ID_NUMBER] = new Student(first, last, this.lastIndex);
		logger.info("New student enrolled: " + students[lastIndex-ID_NUMBER].getStudent());
		return lastIndex;
	}
	
	/**
	 * Retrieves the information for a given student.
	 * The university assigns IDs progressively starting from 10000
	 * 
	 * @param id the ID of the student
	 * 
	 * @return information about the student
	 */
	public String student(int id){
		return students[id-ID_NUMBER].getStudent();
	}
	
// R3
	/**
	 * Activates a new course with the given teacher
	 * Course codes are assigned progressively starting from 10.
	 * 
	 * @param title title of the course
	 * @param teacher name of the teacher
	 * 
	 * @return the unique code assigned to the course
	 */
	public int activate(String title, String teacher){
		if (lastCourse == ID_COURSE-1+MAX_COURSES){
			IO.println("Notenough space to open a new course");
			return -1;
		}

		this.lastCourse++;
		courses[lastCourse-ID_COURSE] = new Course(title, teacher, lastCourse);
		logger.info ("New course activated: " + courses[lastCourse-ID_COURSE].getCourse());
		return lastCourse;
	}
	
	/**
	 * Retrieve the information for a given course.
	 * 
	 * The course information is formatted as a string containing 
	 * code, title, and teacher separated by commas, 
	 * e.g., {@code "10,Object Oriented Programming,James Gosling"}.
	 * 
	 * @param code unique code of the course
	 * 
	 * @return information about the course
	 */
	public String course(int code){
		return courses[code-ID_COURSE].getCourse();
	}
	
// R4
	/**
	 * Register a student to attend a course
	 * @param studentID id of the student
	 * @param courseCode id of the course
	 */
	public void register(int studentID, int courseCode){
		courses[courseCode-ID_COURSE].enrollStudent (students[studentID-ID_NUMBER]);
		students[studentID-ID_NUMBER].setCourse(courses[courseCode-ID_COURSE]);
		logger.info ("Student " + studentID + " signed up for course " + courseCode);
	}
	
	/**
	 * Retrieve a list of attendees.
	 * 
	 * The students appear one per row (rows end with {@code'\n'}) 
	 * and each row is formatted as described in method {@link #student}
	 * 
	 * @param courseCode unique id of the course
	 * @return list of attendees separated by "\n"
	 */
	public String listAttendees(int courseCode){
		return courses [courseCode-ID_COURSE].getStudents();
	}

	/**
	 * Retrieves the study plan for a student.
	 * 
	 * The study plan is reported as a string having
	 * one course per line (i.e. separated by '\n').
	 * The courses are formatted as describe in method {@link #course}
	 * 
	 * @param studentID id of the student
	 * 
	 * @return the list of courses the student is registered for
	 */
	public String studyPlan(int studentID){
		return students [studentID-ID_NUMBER].getCourses();
	}

// R5
	/**
	 * records the grade (integer 0-30) for an exam can 
	 * 
	 * @param studentId the ID of the student
	 * @param courseID	course code 
	 * @param grade		grade ( 0-30)
	 */
	public void exam(int studentId, int courseID, int grade) {
		students[studentId-ID_NUMBER].addMark(grade);
		courses[courseID-ID_COURSE].addMark(grade);
		logger.info ("Student " + studentId + " took an exam in course " + courseID + " with grade " + grade);
	}

	/**
	 * Computes the average grade for a student and formats it as a string
	 * using the following format 
	 * 
	 * {@code "Student STUDENT_ID : AVG_GRADE"}. 
	 * 
	 * If the student has no exam recorded the method
	 * returns {@code "Student STUDENT_ID hasn't taken any exams"}.
	 * 
	 * @param studentId the ID of the student
	 * @return the average grade formatted as a string.
	 */
	public String studentAvg(int studentId) {
		float avg = students[studentId-ID_NUMBER].computeAVG();
		if (avg == -1){
			return "Student " + studentId + " hasn't taken any exams";
		}
		return "Student " + studentId + " : " + avg;
	}
	
	/**
	 * Computes the average grades of all students that took the exam for a given course.
	 * 
	 * The format is the following: 
	 * {@code "The average for the course COURSE_TITLE is: COURSE_AVG"}.
	 * 
	 * If no student took the exam for that course it returns {@code "No student has taken the exam in COURSE_TITLE"}.
	 * 
	 * @param courseId	course code 
	 * @return the course average formatted as a string
	 */
	public String courseAvg(int courseId) {
		float avg = courses[courseId-ID_COURSE].courseAVG();
		if (avg == -1){
			return "No student has taken exam in " + courses[courseId-ID_COURSE].getTitle();
		}
		return "The average for the course " + courses[courseId-ID_COURSE].getTitle() + " is: " + avg;
	}
	

// R6
	/**
	 * Retrieve information for the best students to award a prize.
	 * 
	 * The students' score is evaluated as the average grade of the exams they've taken. 
	 * To take into account the number of exams taken and not only the grades, 
	 * a special bonus is assigned on top of the average grade: 
	 * the number of taken exams divided by the number of courses the student is enrolled to, multiplied by 10.
	 * The bonus is added to the exam average to compute the student score.
	 * 
	 * The method returns a string with the information about the three students with the highest score. 
	 * The students appear one per row (rows are terminated by a new-line character {@code '\n'}) 
	 * and each one of them is formatted as: {@code "STUDENT_FIRSTNAME STUDENT_LASTNAME : SCORE"}.
	 * 
	 * @return info on the best three students.
	 */
	public String topThreeStudents() {
		for (int i = 0; i <= lastIndex - ID_NUMBER; i++){
			students[i].computePoints();
		}
		int max1 = -1, max2 = -1, max3 = -1;
		for (int i = 0; i <= lastIndex - ID_NUMBER; i++){
			if (students[i].computeAVG() == -1){
				continue;
			}
			if (max1 == -1 || students[i].getPoints() >= students[max1].getPoints()){
				max1 = i;
			}
		}
		for (int i = 0; i <= lastIndex - ID_NUMBER; i++){
			if (students[i].computeAVG() == -1){
				continue;
			}
			if (i == max1 || students[i] == null){
				continue;
			}
			if (max2 == -1 || students[i].getPoints() >= students[max2].getPoints()){
				max2 = i;
			}
		}
		for (int i = 0; i <= lastIndex - ID_NUMBER; i++){
			if (students[i].computeAVG() == -1){
				continue;
			}
			if (i == max1 || i == max2 || students[i] == null){
				continue;
			}
			if (max3 == -1 || students[i].getPoints() >= students[max3].getPoints()){
				max3 = i;
			}
		}
		StringBuilder conc = new StringBuilder();
		if (max1 != -1){
			conc.append(students[max1].getName()).append(" ").append(students[max1].getLast()).append(" : ").append(students[max1].getPoints()).append("\n");
			if (max2 != -1){
				conc.append(students[max2].getName()).append(" ").append(students[max2].getLast()).append(" : ").append(students[max2].getPoints()).append("\n");
				if (max3 != -1){
					conc.append(students[max3].getName()).append(" ").append(students[max3].getLast()).append(" : ").append(students[max3].getPoints()).append("\n");
				}
			}
		}
		return conc.toString();
	}

// R7
    /**
     * This field points to the logger for the class that can be used
     * throughout the methods to log the activities.
     */
    public static final Logger logger = Logger.getLogger("University");
	

}
