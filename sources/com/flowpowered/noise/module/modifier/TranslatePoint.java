package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/TranslatePoint.class */
public class TranslatePoint extends Module {
    public static final double DEFAULT_TRANSLATE_POINT_X = 0.0d;
    public static final double DEFAULT_TRANSLATE_POINT_Y = 0.0d;
    public static final double DEFAULT_TRANSLATE_POINT_Z = 0.0d;
    private double xTranslation;
    private double yTranslation;
    private double zTranslation;

    public TranslatePoint() {
        super(1);
        this.xTranslation = 0.0d;
        this.yTranslation = 0.0d;
        this.zTranslation = 0.0d;
    }

    public double getXTranslation() {
        return this.xTranslation;
    }

    public void setXTranslation(double xTranslation) {
        this.xTranslation = xTranslation;
    }

    public double getYTranslation() {
        return this.yTranslation;
    }

    public void setYTranslation(double yTranslation) {
        this.yTranslation = yTranslation;
    }

    public double getZTranslation() {
        return this.zTranslation;
    }

    public void setZTranslation(double zTranslation) {
        this.zTranslation = zTranslation;
    }

    public void setTranslations(double x, double y, double z) {
        setXTranslation(x);
        setYTranslation(y);
        setZTranslation(z);
    }

    @Override // com.flowpowered.noise.module.Module
    public int getSourceModuleCount() {
        return 1;
    }

    @Override // com.flowpowered.noise.module.Module
    public double getValue(double x, double y, double z) {
        if (this.sourceModule[0] == null) {
            throw new NoModuleException();
        }
        return this.sourceModule[0].getValue(x + this.xTranslation, y + this.yTranslation, z + this.zTranslation);
    }
}
