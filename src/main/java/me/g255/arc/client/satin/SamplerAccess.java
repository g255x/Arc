package me.g255.arc.client.satin;

import java.util.List;

public interface SamplerAccess {
   boolean hasSampler(String shader162);

   List getSamplerNames();

   List getSamplerShaderLocs();
}
