package arena;

import java.util.Objects;

public class Warrior extends Hero implements Castable, Restable {

    private final int armor;

    public Warrior(String name, int maxHealth, int baseAttack, int armor) {
        super(name, maxHealth, baseAttack);
        if (armor < 0) {
            throw new IllegalArgumentException("Броня не может быть отрицательной");
        }
        this.armor = armor;
    }

    public int getArmor() {
        return armor;
    }

    @Override
    public void takeDamage(int damage) {
        if (damage <= 0) {
            return;
        }
        int finalDamage = Math.max(1, damage - armor);
        super.takeDamage(finalDamage);
    }

    @Override
    public void attack(Hero target) {
        Objects.requireNonNull(target, "Цель атаки не может быть null");
        System.out.println("Воин " + getName() + " рубит мечом героя " + target.getName()
                + " (сила удара: " + getBaseAttack() + ")");
        target.takeDamage(getBaseAttack());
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
        return getHealth() * 2 < getMaxHealth();
    }

    @Override
    public void castSpecialSkill(Hero target) {
        Objects.requireNonNull(target, "Цель умения не может быть null");
        if (!canCast()) {
            System.out.println("Воин попытался ударить щитом, но потерял равновесие!");
            return;
        }
        int damage = getBaseAttack() + armor * 2;
        System.out.println("Воин " + getName() + " бьёт щитом героя " + target.getName()
                + " (сила удара: " + damage + ")");
        target.takeDamage(damage);
    }

    @Override
    public boolean needsRest() {
        return getHealth() * 100 < getMaxHealth() * 15;
    }

    @Override
    public void rest() {
        int healAmount = armor * 2;
        heal(healAmount);
        System.out.println("Воин " + getName() + " переводит дух и восстанавливает здоровье: " + healAmount
                + " (здоровье: " + getHealth() + "/" + getMaxHealth() + ")");
    }

    @Override
    public String getStatus() {
        return super.getStatus() + ", броня " + armor;
    }
}
