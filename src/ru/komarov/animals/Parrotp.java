package ru.komarov.animals;

public class Parrotp {

    public Parrotp() {
    }

    public void sing(){
        System.out.println("AAAAAAAA!");
    }

    public static class CatParrot extends Parrotp{ //Наследование мусор, но тут только ради наследования ссылки
        private Meowable meowable;

        public CatParrot(Meowable meowable) {
            this.meowable = meowable;
        }

        @Override
        public void sing(){
            meowable.meow();
        }
    }

}
