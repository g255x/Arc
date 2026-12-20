package me.g255.arc.client.model.render;

import me.g255.arc.client.render.IdentifierNativeImageBackedTextureManager;

public record TextureWidthTextureHeight(int textureWidth, int textureHeight, int width, int height, char value, IdentifierNativeImageBackedTextureManager owner) {
}
