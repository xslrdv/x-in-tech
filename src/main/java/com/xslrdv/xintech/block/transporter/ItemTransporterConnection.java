package com.xslrdv.xintech.block.transporter;

import net.minecraft.util.StringRepresentable;

public enum ItemTransporterConnection implements StringRepresentable {
    NONE("none"),
    CONNECTED("connected"),
    EXTRACT("extract");

    private final String name;

    ItemTransporterConnection(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public boolean isConnected() {
        return this != NONE;
    }

    public boolean isExtract() {
        return this == EXTRACT;
    }

    public ItemTransporterConnection next() {
        return switch (this) {
            case NONE -> CONNECTED;
            case CONNECTED -> EXTRACT;
            case EXTRACT -> NONE;
        };
    }
}
