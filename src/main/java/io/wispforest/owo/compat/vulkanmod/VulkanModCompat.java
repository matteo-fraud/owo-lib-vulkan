package io.wispforest.owo.compat.vulkanmod;

import net.fabricmc.loader.api.FabricLoader;
import org.jetbrains.annotations.ApiStatus;

/**
 * VulkanMod replaces the vanilla GUI renderer's index-buffer handling with a version that only
 * derives the correct vertex count for {@link com.mojang.blaze3d.vertex.VertexFormat.Mode#QUADS}
 * and {@link com.mojang.blaze3d.vertex.VertexFormat.Mode#TRIANGLES} pipelines. Any GUI pipeline
 * using {@code TRIANGLE_FAN} or {@code TRIANGLE_STRIP} (as owo's circle/ring widgets do) ends up
 * with a miscalculated vertex count under VulkanMod, corrupting those shapes. Since VulkanMod is
 * out of scope for changes, owo instead avoids those two vertex formats whenever VulkanMod is present.
 */
@ApiStatus.Internal
public final class VulkanModCompat {

    public static final boolean LOADED = FabricLoader.getInstance().isModLoaded("vulkanmod");

    private VulkanModCompat() {}
}
