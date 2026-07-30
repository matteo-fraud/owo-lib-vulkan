package io.wispforest.owo.ui.renderstate;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.wispforest.owo.ui.core.Color;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.render.state.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;

public record RingElementRenderState(
    RenderPipeline pipeline,
    Matrix3x2f pose,
    ScreenRectangle scissorArea,
    int centerX,
    int centerY,
    double angleFrom,
    double angleTo,
    int segments,
    double innerRadius,
    double outerRadius,
    Color innerColor,
    Color outerColor
) implements GuiElementRenderState {
    @Override
    public void buildVertices(VertexConsumer vertices) {
        double angleStep = Math.toRadians(this.angleTo - this.angleFrom) / this.segments;
        int inColor = this.innerColor.argb();
        int outColor = this.outerColor.argb();

        if (this.pipeline.getVertexFormatMode() == VertexFormat.Mode.TRIANGLES) {
            // pipelines using this mode expect a flat triangle list rather than a strip, so each
            // quad-shaped ring segment is emitted as two independent triangles
            for (int i = 1; i <= this.segments; i++) {
                double theta0 = Math.toRadians(this.angleFrom) + (i - 1) * angleStep;
                double theta1 = Math.toRadians(this.angleFrom) + i * angleStep;

                float outerX0 = (float) (this.centerX - Math.cos(theta0) * this.outerRadius);
                float outerY0 = (float) (this.centerY - Math.sin(theta0) * this.outerRadius);
                float innerX0 = (float) (this.centerX - Math.cos(theta0) * this.innerRadius);
                float innerY0 = (float) (this.centerY - Math.sin(theta0) * this.innerRadius);

                float outerX1 = (float) (this.centerX - Math.cos(theta1) * this.outerRadius);
                float outerY1 = (float) (this.centerY - Math.sin(theta1) * this.outerRadius);
                float innerX1 = (float) (this.centerX - Math.cos(theta1) * this.innerRadius);
                float innerY1 = (float) (this.centerY - Math.sin(theta1) * this.innerRadius);

                vertices.addVertexWith2DPose(this.pose, outerX0, outerY0).setColor(outColor);
                vertices.addVertexWith2DPose(this.pose, innerX0, innerY0).setColor(inColor);
                vertices.addVertexWith2DPose(this.pose, outerX1, outerY1).setColor(outColor);

                vertices.addVertexWith2DPose(this.pose, innerX0, innerY0).setColor(inColor);
                vertices.addVertexWith2DPose(this.pose, innerX1, innerY1).setColor(inColor);
                vertices.addVertexWith2DPose(this.pose, outerX1, outerY1).setColor(outColor);
            }
            return;
        }

        for (int i = 0; i <= this.segments; i++) {
            double theta = Math.toRadians(this.angleFrom) + i * angleStep;

            vertices.addVertexWith2DPose(this.pose, (float) (this.centerX - Math.cos(theta) * this.outerRadius), (float) (this.centerY - Math.sin(theta) * this.outerRadius))
                .setColor(outColor);
            vertices.addVertexWith2DPose(this.pose, (float) (this.centerX - Math.cos(theta) * this.innerRadius), (float) (this.centerY - Math.sin(theta) * this.innerRadius))
                .setColor(inColor);
        }
    }

    @Override
    public RenderPipeline pipeline() {
        return this.pipeline;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }

    @Override
    public @Nullable ScreenRectangle scissorArea() {
        return this.scissorArea;
    }

    @Override
    public ScreenRectangle bounds() {
        var screenRect = new ScreenRectangle(
            new ScreenPosition((int) (this.centerX - this.outerRadius), (int) (this.centerY - this.outerRadius)),
            (int) Math.ceil(this.outerRadius * 2),
            (int) Math.ceil(this.outerRadius * 2)
        ).transformMaxBounds(this.pose);

        return this.scissorArea != null ? this.scissorArea.intersection(screenRect) : screenRect;
    }
}
