package ru.komarov.animals;

public class ParrotMeow implements Meowable{
    private Parrotp parrot;

    public ParrotMeow(Parrotp parrot) {
        this.parrot = parrot;
    }

    @Override
    public void meow(){
        parrot.sing();
    }
}
