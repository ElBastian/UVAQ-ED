import java.util.Scanner;
import java.util.ArrayList;

public class App {
    static Scanner scan = new Scanner(System.in);
    static ArrayList<Subject> mySubjects = new ArrayList<Subject>();

    public static void main(String[] args) throws Exception {

        while (true) {
            System.out.println("\nOption:");
            System.out.println("1. Add Subject");
            System.out.println("2. List Subjects");
            System.out.println("3. Add Topic");
            System.out.println("4. List Topics");
            System.out.println("5. Exit");

            int option = scan.nextInt();
            switch (option) {
                case 1:
                    addSubject();
                    break;
                case 2:
                    listSubjects();
                    break;
                case 3:
                    addSubjectTopic();
                    break;
                case 4:
                    for (Subject sub : mySubjects) {
                        System.out.println("======= " + sub.getName() + " =========");
                        listTopics(sub.getTopics(), "");
                    }
                    break;
                case 5:
                    System.exit(0);
                    break;
                default:
                    break;
            }
        }

    }

    public static void addSubject() {
        System.out.println("\nEnter code:");
        String code = scan.next();
        scan.nextLine();
        System.out.println("Enter name:");
        String name = scan.next();
        scan.nextLine();

        mySubjects.add(new Subject(code, name));
    }

    public static void listSubjects() {
        System.out.println("\nSubjects:");
        for (Subject subj : mySubjects) {
            System.out.println(subj.getCode() + " - " + subj.getName());
        }
    }

    public static void addSubjectTopic() {
        listSubjects();

        System.out.println("\nSelect subject");
        String code = scan.next();
        scan.nextLine();
        Subject selected = null;

        for (Subject sub : mySubjects) {
            if (sub.getCode().equalsIgnoreCase(code)) {
                selected = sub;
                break;
            }
        }
        if (selected == null) {
            System.out.println("Subject not found");
            addSubjectTopic();
            return;
        }
        System.out.println("Select main topic:\n");
        String topicNumber = "";
        listTopics(selected.getTopics(), topicNumber);

        String selectedTopicNumber = scan.next();
        scan.nextLine();
        boolean found = addTopic(selected.getTopics(), topicNumber, selectedTopicNumber);          //

        if (!found) {
            System.out.println("Subject dont exist");
        }
    }

    public static void listTopics(ArrayList<Topic> topics, String topicNumber) {
        int subTopicNumber = 0;
        for (Topic top : topics) {
            subTopicNumber++;
            String newTopicNumber = topicNumber + subTopicNumber + ".";
            System.out.println(newTopicNumber + " - " + top.getID() + " - " + top.getName());

            if (top.geTopics().size() > 0) {
                listTopics(top.geTopics(), newTopicNumber);
            }
        }
    }

    public static boolean addTopic(ArrayList<Topic> topics, String topicNumber, String selectedTopicNumber) {
        int subTopicNumber = 0;
        for (Topic top : topics) {
            subTopicNumber++;

            String newTopicNumber = topicNumber + subTopicNumber + ".";

            if (newTopicNumber.equals(selectedTopicNumber)) {
                System.out.println("Enter ID:");
                int topicID = scan.nextInt();
                scan.nextLine();
                System.out.println("Enter name:");
                String topicName = scan.nextLine();

                top.addTopic(new Topic(topicID, topicName));
                return true;
            }
            if (top.geTopics().size() > 0) {
                if (addTopic(top.geTopics(), newTopicNumber, selectedTopicNumber)) {
                    return true;
                }
            }
        }
        return false;
    }
}