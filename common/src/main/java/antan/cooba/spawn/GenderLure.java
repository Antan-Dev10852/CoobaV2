package antan.cooba.spawn;

import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;

public final class GenderLure {
    private GenderLure() {
    }

    public static boolean apply(Pokemon target, Pokemon holder) {
        Gender holderGender = holder.getGender();
        Gender targetGender = target.getGender();
        if (holderGender == Gender.GENDERLESS || targetGender == Gender.GENDERLESS) {
            return false;
        }
        Gender wanted = holderGender == Gender.MALE ? Gender.FEMALE : Gender.MALE;
        if (targetGender == wanted) {
            return false;
        }
        float maleRatio = target.getSpecies().getMaleRatio();
        if (maleRatio <= 0f || maleRatio >= 1f) {
            return false;
        }
        target.setGender(wanted);
        return true;
    }
}
