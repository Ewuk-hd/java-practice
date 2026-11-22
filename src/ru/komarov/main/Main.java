package ru.komarov.main;

import ru.komarov.generics.Flow;

import java.util.List;

class Main {
    public static void main(String[] args) {
        MainTest.task6_1_1();
        MainTest.task6_1_2();
        MainTest.task6_1_4();
        MainTest.task6_1_5();
        MainTest.task6_1_6();
        MainTest.task6_2_1();
        MainTest.task6_2_2();
        MainTest.task6_2_3();
        MainTest.task6_2_4();
        MainTest.taskClosedLineIterator();
        MainTest.taskMixedLine();

        //есть лист строк, убираем оттуда пустые, убираем все что начинается с буквы, оставшиеся парсим в числа
        //числа складываем, выводим на экран
        int res = Flow.of(List.of("dsfsd", "", "12", "5", "7"))
                .filter(x->!x.isBlank())
                .filter(x -> Character.isDigit(x.charAt(0)))
                .map(x -> Integer.parseInt(x))
                .reduce((x, y)-> x + y)
                .get()
                .orElse(0);
        System.out.println(res);
    }
}
