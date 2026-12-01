package ru.komarov.study;

import ru.komarov.generics.MyComparable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

//Делаем шаблон "Команда" - запоминаем действие, а действие - это поведение. Действий множество
public class Student implements Cloneable, MyComparable<Student> {
    private String name;
    private List<Integer> marks;
    private final MarkRule rule;
    private List<Undoable> actions = new ArrayList<>();

    public Student(String name, int... marks) {
        this(name, null, marks);
    }

    public Student(String name, MarkRule rule, int... marks) {
        this.name = name;
        this.rule = rule;
        this.marks = toList(marks);
    }

    public Student(Student s) {
        this.name = s.getName();
        this.marks = new ArrayList<>(s.marks);
        this.rule = s.rule;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        String copyName = this.name; //запомнили имя
        this.name = name;

        actions.add(() -> this.name = copyName); //Обратное действие
    }

    public List<Integer> getMarks() {
        return new ArrayList<>(marks);
    }

    public void setMarks(int... marks) {
        List<Integer> copyGrades = new ArrayList<>(this.marks); //Запомнили оценки
        this.marks = toList(marks);

        actions.add(() -> this.marks = copyGrades); //Обратное действие
    }

    public void addMark(int mark) {
        checkMark(mark);
        marks.add(mark);

        actions.add(() -> marks.removeLast()); //обратное действие
    }

    public void removeLast() {
        int last = marks.removeLast();
        actions.add(() -> marks.add(last)); //обратное действие
    }

    public void ondo() {
        if (!actions.isEmpty()) {
            actions.removeLast().make();
        }
    }

    public void addEvaluations(int... eval) {
        List<Integer> newMarks = toList(eval);
        if (newMarks.isEmpty()) {
            return;
        }

        int previousSize = marks.size();
        marks.addAll(newMarks);
        actions.add(() -> marks.subList(previousSize, marks.size()).clear());
    }

    public Memento save() {
        return new Memento(name, marks);
    }

    public void load(Memento memento) {
        Objects.requireNonNull(memento);
        for (int mark : memento.marks) {
            checkMark(mark);
        }

        name = memento.name;
        marks = new ArrayList<>(memento.marks);
        actions.clear();
    }

    public static final class Memento {
        private final String name;
        private final List<Integer> marks;

        private Memento(String name, List<Integer> marks) {
            this.name = name;
            this.marks = List.copyOf(marks);
        }
    }

    private ArrayList<Integer> toList(int... marks) {
        ArrayList<Integer> result = new ArrayList<>();
        if (marks != null) {
            for (int mark : marks) {
                checkMark(mark);
                result.add(mark);
            }
        }
        return result;
    }

    private void checkMark(int mark) {
        if (rule != null && !rule.isValid(mark)) {
            throw new IllegalGradeException("Недопустимая оценка " + mark + " у студента " + name);
        }
    }

    public double getAverage() {
        if (marks.isEmpty()) {
            return 0;
        }

        double sum = 0;
        for (int mark : marks) {
            sum += mark;
        }
        return sum / marks.size();
    }

    public boolean isExcellent() {
        if (marks.isEmpty()) {
            return false;
        }

        for (int mark : marks) {
            if (mark != 5) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int compare(Student s) {
        return Double.compare(getAverage(), s.getAverage());
    }

    @Override
    public Student clone() {
        try {
            Student copy = (Student) super.clone();
            copy.marks = new ArrayList<>(marks);
            copy.actions = new ArrayList<>();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Student s = (Student) o;
        return Objects.equals(name, s.name)
                && getAverage() == s.getAverage();
    }

    @Override
    public int hashCode() {
        int nameHash = name == null ? 0 : name.hashCode();
        return 31 * nameHash + Double.hashCode(getAverage());
    }

    @Override
    public String toString() {
        return name + ": " + marks;
    }
}