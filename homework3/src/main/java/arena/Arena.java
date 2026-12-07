package arena;

public class Arena {

    private final Hero fighter1;
    private final Hero fighter2;
    private int roundCounter;

    public Arena(Hero fighter1, Hero fighter2) {
        if (fighter1 == null || fighter2 == null) {
            throw new IllegalArgumentException("Для поединка нужны два бойца");
        }
        if (fighter1 == fighter2) {
            throw new IllegalArgumentException("Боец не может сражаться сам с собой");
        }
        this.fighter1 = fighter1;
        this.fighter2 = fighter2;
    }

    public void startTournament() {
        System.out.println("Бой начинается: " + fighter1.getName() + " против " + fighter2.getName());
        while (fighter1.isAlive() && fighter2.isAlive()) {
            roundCounter++;
            System.out.println();
            System.out.println("===== Раунд " + roundCounter + " =====");

            Hero attacker;
            Hero defender;
            if (Math.random() < 0.5) {
                attacker = fighter1;
                defender = fighter2;
            } else {
                attacker = fighter2;
                defender = fighter1;
            }

            playTurn(attacker, defender);
            if (defender.isAlive()) {
                playTurn(defender, attacker);
            }

            System.out.println("--- Состояние бойцов ---");
            System.out.println(fighter1.getStatus());
            System.out.println(fighter2.getStatus());
        }

        Hero winner = fighter1.isAlive() ? fighter1 : fighter2;
        System.out.println();
        System.out.println("Бой окончен за " + roundCounter + " раундов. Победитель: " + winner.getName() + "!");
    }

    private void playTurn(Hero actor, Hero target) {
        ActionType action = actor.makeTurn(target);
        System.out.println("Игрок " + actor.getName() + " совершил действие: " + action.getTitle());
    }
}
