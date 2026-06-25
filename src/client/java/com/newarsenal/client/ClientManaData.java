package com.newarsenal.client;

import com.newarsenal.attachment.ManaData;

public class ClientManaData {
    private static float mana = ManaData.MAX_MANA;

    public static float getMana() {
        return mana;
    }

    public static void setMana(float mana) {
        ClientManaData.mana = mana;
    }
}
