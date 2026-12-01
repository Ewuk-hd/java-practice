package ru.komarov.animals;

public class Catc implements  Meowable {
    private int count;
    private Meowable cat;

    public Catc(Meowable cat){
        this.cat = cat;
    }

    @Override
    public void meow(){
        cat.meow();
        count++;
    }

    public int getCount(){
        return count;
    }

}
