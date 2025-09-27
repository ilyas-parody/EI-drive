import java.util.*;

// ========================= BEHAVIORAL PATTERNS =============================

// 1. Observer Pattern (Behavioral)
interface Observer { void update(String msg); }
class Student implements Observer {
    String name;
    Student(String n){ name=n; }
    public void update(String msg){ System.out.println(name+" got notified: "+msg); }
}
class Classroom {
    List<Observer> observers=new ArrayList<>();
    void addObserver(Observer o){ observers.add(o); }
    void notifyObservers(String msg){ for(Observer o:observers) o.update(msg); }
}

// 2. Strategy Pattern (Behavioral)
interface PaymentStrategy { void pay(int amount); }
class CreditCardPayment implements PaymentStrategy {
    public void pay(int amount){ System.out.println("Paid "+amount+" using Credit Card"); }
}
class UpiPayment implements PaymentStrategy {
    public void pay(int amount){ System.out.println("Paid "+amount+" using UPI"); }
}
class PaymentContext {
    PaymentStrategy strategy;
    void setStrategy(PaymentStrategy s){ strategy=s; }
    void pay(int amt){ strategy.pay(amt); }
}

// ========================= CREATIONAL PATTERNS =============================

// 3. Singleton Pattern (Creational)
class Config {
    private static Config instance;
    private Config(){}
    public static Config getInstance(){
        if(instance==null) instance=new Config();
        return instance;
    }
    void show(){ System.out.println("Singleton Config Object: "+this.hashCode()); }
}

// 4. Factory Pattern (Creational)
interface Course { void teach(); }
class JavaCourse implements Course { public void teach(){ System.out.println("Teaching Java"); } }
class PythonCourse implements Course { public void teach(){ System.out.println("Teaching Python"); } }
class CourseFactory {
    static Course getCourse(String type){
        if(type.equalsIgnoreCase("java")) return new JavaCourse();
        else return new PythonCourse();
    }
}

// ========================= STRUCTURAL PATTERNS =============================

// 5. Adapter Pattern (Structural)
class LegacyProjector {
    void displayOld(String text){ System.out.println("Old Projector: "+text); }
}
interface ModernDisplay { void display(String text); }
class ProjectorAdapter implements ModernDisplay {
    LegacyProjector legacy=new LegacyProjector();
    public void display(String text){ legacy.displayOld(text); }
}

// 6. Decorator Pattern (Structural)
interface Assignment { String getDescription(); }
class BasicAssignment implements Assignment {
    public String getDescription(){ return "Assignment Document"; }
}
class PlagiarismChecked implements Assignment {
    Assignment assignment;
    PlagiarismChecked(Assignment a){ assignment=a; }
    public String getDescription(){ return assignment.getDescription()+", with Plagiarism Check"; }
}

// ========================= DEMO MAIN =============================
public class DesignPatternDemo {
    public static void main(String[] args) {
        // Observer
        Classroom c=new Classroom();
        c.addObserver(new Student("Alice"));
        c.addObserver(new Student("Bob"));
        c.notifyObservers("New Assignment Posted!");

        // Strategy
        PaymentContext pc=new PaymentContext();
        pc.setStrategy(new CreditCardPayment());
        pc.pay(500);
        pc.setStrategy(new UpiPayment());
        pc.pay(200);

        // Singleton
        Config.getInstance().show();
        Config.getInstance().show();

        // Factory
        Course java=CourseFactory.getCourse("java");
        java.teach();
        Course py=CourseFactory.getCourse("python");
        py.teach();

        // Adapter
        ModernDisplay display=new ProjectorAdapter();
        display.display("Welcome to Class!");

        // Decorator
        Assignment a=new BasicAssignment();
        Assignment checked=new PlagiarismChecked(a);
        System.out.println(checked.getDescription());
    }
}
