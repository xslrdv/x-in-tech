package com.xslrdv.xintech.client.sound;

import com.xslrdv.xintech.block.entity.FabricatorBlockEntity;
import com.xslrdv.xintech.registry.ModSounds;
import net.minecraft.client.Minecraft;

public class FabricatorSoundHelper {
    public static Object play(FabricatorBlockEntity be) {
        FabricatorSoundInstance instance = new FabricatorSoundInstance(be, ModSounds.FABRICATOR_WORK.get());
        Minecraft.getInstance().getSoundManager().play(instance);
        return instance;
    }

    public static boolean isStopped(Object sound) {
        return sound instanceof FabricatorSoundInstance instance && instance.isStopped();
    }

    public static void stop(Object sound) {
        if (sound instanceof FabricatorSoundInstance instance) {
            Minecraft.getInstance().getSoundManager().stop(instance);
        }
    }
}
