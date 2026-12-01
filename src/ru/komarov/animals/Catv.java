package ru.komarov.animals;

public class Catv implements Meowable {
    private Meowable cat;

    public Catv(Meowable cat){
        this.cat = cat;
    }

    @Override
    public void meow(){
        System.out.println("Внимание");
        cat.meow();

    }

}
