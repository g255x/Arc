package me.g255.arc.client.handler;

import java.util.function.Supplier;
import net.minecraft.text.MutableText;

public interface MutableTextHandler {
   MutableText createNarrationMessage(Supplier otherSupplier);
}
