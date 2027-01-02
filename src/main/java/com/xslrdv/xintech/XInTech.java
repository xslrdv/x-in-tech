/*
* X in Tech - An industrial sci-fi mod representing the author's personal vision of the game, adding sci-fi technology to support your entire survival journey.
* Copyright (C) 2026 xslrdv
*
* This program is free software: you can redistribute it and/or modify
* it under the terms of the GNU Affero General Public License as published
* by the Free Software Foundation, either version 3 of the License.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU Affero General Public License for more details.
*
* You should have received a copy of the GNU Affero General Public License
* along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package com.xslrdv.xintech;

import com.xslrdv.xintech.registry.ModBlockEntities;
import com.xslrdv.xintech.registry.ModBlocks;
import com.xslrdv.xintech.registry.ModCapabilities;
import com.xslrdv.xintech.registry.ModCreativeTabs;
import com.xslrdv.xintech.registry.ModDataComponents;
import com.xslrdv.xintech.registry.ModDataMaps;
import com.xslrdv.xintech.registry.ModItems;
import com.xslrdv.xintech.registry.ModMenus;
import com.xslrdv.xintech.registry.ModRecipes;
import com.xslrdv.xintech.registry.ModSounds;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.fml.ModContainer;

import net.minecraft.resources.Identifier;

@Mod(XInTech.MODID)
public class XInTech {
    public static final String MODID = "xintech";
	public static final Logger LOGGER = LogUtils.getLogger();

    public XInTech(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeMod.enableMilkFluid();

        ModDataComponents.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModCapabilities.register(modEventBus);
        ModRecipes.register(modEventBus);
        ModSounds.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModDataMaps.register(modEventBus);

    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
