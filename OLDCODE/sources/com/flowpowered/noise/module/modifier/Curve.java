package com.flowpowered.noise.module.modifier;

import com.flowpowered.noise.Utils;
import com.flowpowered.noise.exception.NoModuleException;
import com.flowpowered.noise.module.Module;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Curve.class */
public class Curve extends Module {
    private final List<ControlPoint> controlPoints;

    public Curve() {
        super(1);
        this.controlPoints = new ArrayList();
    }

    public void addControlPoint(double inputValue, double outputValue) {
        int index = findInsertionPos(inputValue);
        insertAtPos(index, inputValue, outputValue);
    }

    public ControlPoint[] getControlPoints() {
        return (ControlPoint[]) this.controlPoints.toArray();
    }

    public void clearAllControlPoints() {
        this.controlPoints.clear();
    }

    private int findInsertionPos(double inputValue) {
        int insertionPos = 0;
        while (insertionPos < this.controlPoints.size() && inputValue >= this.controlPoints.get(insertionPos).inputValue) {
            if (inputValue != this.controlPoints.get(insertionPos).inputValue) {
                insertionPos++;
            } else {
                throw new IllegalArgumentException("inputValue must be unique");
            }
        }
        return insertionPos;
    }

    private void insertAtPos(int insertionPos, double inputValue, double outputValue) {
        ControlPoint newPoint = new ControlPoint();
        newPoint.inputValue = inputValue;
        newPoint.outputValue = outputValue;
        this.controlPoints.add(insertionPos, newPoint);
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
        int size = this.controlPoints.size();
        if (size < 4) {
            throw new RuntimeException("Curve module must have at least 4 control points");
        }
        double sourceModuleValue = this.sourceModule[0].getValue(x, y, z);
        int indexPos = 0;
        while (indexPos < size && sourceModuleValue >= this.controlPoints.get(indexPos).inputValue) {
            indexPos++;
        }
        int lastIndex = size - 1;
        int index0 = Utils.clamp(indexPos - 2, 0, lastIndex);
        int index1 = Utils.clamp(indexPos - 1, 0, lastIndex);
        int index2 = Utils.clamp(indexPos, 0, lastIndex);
        int index3 = Utils.clamp(indexPos + 1, 0, lastIndex);
        if (index1 == index2) {
            return this.controlPoints.get(index1).outputValue;
        }
        double input0 = this.controlPoints.get(index1).inputValue;
        double input1 = this.controlPoints.get(index2).inputValue;
        double alpha = (sourceModuleValue - input0) / (input1 - input0);
        return Utils.cubicInterp(this.controlPoints.get(index0).outputValue, this.controlPoints.get(index1).outputValue, this.controlPoints.get(index2).outputValue, this.controlPoints.get(index3).outputValue, alpha);
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:com/flowpowered/noise/module/modifier/Curve$ControlPoint.class */
    public static class ControlPoint {
        private double inputValue;
        private double outputValue;
    }
}
