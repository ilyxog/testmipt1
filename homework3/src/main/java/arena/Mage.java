package arena;

import java.util.Objects;

public class Mage extends Hero implements Castable, Restable {

    private static final int SHOT_MANA_COST = 10;
    private static final int STAFF_MANA_GAIN = 5;
    private static final int FIREBALL_MANA_COST = 25;

    private final int maxMana;
    private int mana;

    public Mage(String name, int maxHealth, int baseAttack, int maxMana) {
        super(name, maxHealth, baseAttack);
        if (maxMana < MIN_STAT_VALUE) {
            throw new IllegalArgumentException("Максимальная мана не может быть меньше " + MIN_STAT_VALUE);
        }
        this.maxMana = maxMana;
        this.mana = maxMana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public int getMana() {
        return mana;
    }

    @Override
    public void attack(Hero target) {
        Objects.requireNonNull(target, "Цель атаки не может быть null");
        if (mana >= SHOT_MANA_COST) {
            int damage = getBaseAttack() * 2;
            mana -= SHOT_MANA_COST;
            System.out.println("Маг " + getName() + " запускает магический выстрел в героя " + target.getName()
                    + " (сила удара: " + damage + ", мана: " + mana + "/" + maxMana + ")");
            target.takeDamage(damage);
        } else {
            int damage = getBaseAttack() / 2;
            mana = Math.min(maxMana, mana + STAFF_MANA_GAIN);
            System.out.println("Маг " + getName() + " бьёт посохом героя " + target.getName()
                    + " (сила удара: " + damage + ") и восстанавливает ману (мана: " + mana + "/" + maxMana + ")");
            target.takeDamage(damage);
        }
    }

    @Override
    public ActionType makeTurn(Hero target) {
        if (canCast()) {
            castSpecialSkill(target);
            return ActionType.SPECIAL_SKILL;
        }
        if (needsRest()) {
            rest();
            return ActionType.REST;
        }
        attack(target);
        return ActionType.BASE_ATTACK;
    }

    @Override
    public boolean canCast() {
        return mana >= FIREBALL_MANA_COST;
    }

    @Override
    public void castSpecialSkill(Hero target) {
        Objects.requireNonNull(target, "Цель заклинания не может быть null");
        if (!canCast()) {
            System.out.println("Маг " + getName() + " не смог сотворить огненную глыбу: не хватает маны!");
            return;
        }
        int damage = getBaseAttack() * 3;
        mana -= FIREBALL_MANA_COST;
        System.out.println("Маг " + getName() + " бросает огненную глыбу в героя " + target.getName()
                + " (сила удара: " + damage + ", мана: " + mana + "/" + maxMana + ")");
        target.takeDamage(damage);
    }

    @Override
    public boolean needsRest() {
        return mana == 0 || getHealth() * 100 < getMaxHealth() * 30;
    }

    @Override
    public void rest() {
        mana = maxMana;
        heal(getBaseAttack());
        System.out.println("Маг " + getName() + " уходит в исцеляющую медитацию: мана восстановлена до "
                + maxMana + ", здоровье: " + getHealth() + "/" + getMaxHealth());
    }

    @Override
    public String getStatus() {
        return super.getStatus() + ", мана " + mana + "/" + maxMana;
    }
}
