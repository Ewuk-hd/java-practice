package ru.komarov.generics;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.*;

//Встроенные интерфейсы из java.util.function (в скобках - наш аналог из прошлого решения):
//Function<T, P>     - P apply(T t)           - превращает T в P (MyFunction)
//Predicate<T>       - boolean test(T t)      - отвечает, подходит элемент или нет (Filter)
//BinaryOperator<T>  - T apply(T a, T b)      - соединяет два T в один T (Reducer)
//Supplier<P>        - P get()                - создаёт значение «из ничего» (Creator)
//BiConsumer<P, T>   - void accept(P p, T t)  - что-то делает с двумя значениями и ничего не возвращает (Adder)

public class Flow<T> {
    private final List<T> value;
    private final List lstActions = new ArrayList();
    private BinaryOperator<T> reducer;  //запомненный reduce
    private Supplier creator;           //запомненный collect: как создать коллекцию
    private BiConsumer accumulator;     //запомненный collect: как добавить элемент

    private Flow(List<T> value) {
        this.value = new ArrayList<>(value);
    }

    public static <T> Flow<T> of(List<T> value) {
        return new Flow<>(value);
    }

    public <P> Flow<P> map(Function<T, P> fun) {
        lstActions.add(fun);
        return (Flow<P>) this;
    }

    public Flow<T> filter(Predicate<T> obj) {
        lstActions.add(obj);
        return this;
    }

    //Применяет все сохранённые действия по порядку к каждому элементу - O(n * число действий) = O(n)
    private List<T> apply() {
        List<T> result = new ArrayList<>();
        for (Object item : value) {
            boolean keep = true;
            for (Object action : lstActions) {
                if (action instanceof Predicate) {
                    if (!((Predicate<Object>) action).test(item)) { //фильтр не пропустил - элемент выкидываем
                        keep = false;
                        break;
                    }
                } else {
                    item = ((Function<Object, Object>) action).apply(item); //map - заменяем элемент результатом
                }
            }
            if (keep) result.add((T) item);
        }
        return result;
    }

    public Flow<T> reduce(BinaryOperator<T> conv) {
        reducer = conv;     //только запоминаем - O(1)
        return this;
    }

    public <P> Flow<P> collect(Supplier<P> creator, BiConsumer<P, T> accumulator) {
        this.creator = creator;         //только запоминаем - O(1)
        this.accumulator = accumulator;
        return (Flow<P>) this;
    }

    //Конечный вызов: тут выполняются все запомненные действия - O(n)
    public Optional<T> get() {
        List<T> list = apply();
        if (creator != null) {          //был collect - собираем коллекцию
            Object res = creator.get();
            for (Object item : list) {
                accumulator.accept(res, item);
            }
            return Optional.of((T) res);
        }
        if (reducer == null) {
            throw new IllegalStateException("Перед get() нужно вызвать reduce или collect");
        }
        if (list.isEmpty()) {           //был reduce, но элементов не осталось
            return Optional.empty();
        }
        T res = list.get(0);
        for (int i = 1; i < list.size(); i++) {
            res = reducer.apply(res, list.get(i));
        }
        return Optional.of(res);
    }
}
