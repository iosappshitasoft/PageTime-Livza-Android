package com.cashgate.chobi.Zego.pkbattle.activity;

import android.content.Context;
import android.graphics.Bitmap;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.renderscript.Type;

public class BlurUtils {
    public static Bitmap blur(Context context, Bitmap inputBitmap, float radius) {
        RenderScript renderScript = RenderScript.create(context);

        // Create an allocation from the bitmap
        Allocation input = Allocation.createFromBitmap(renderScript, inputBitmap);
        Allocation output = Allocation.createTyped(renderScript, input.getType());

        // Create a script to perform the blur operation
        ScriptIntrinsicBlur script = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
        script.setInput(input);
        script.setRadius(radius);

        // Run the blur script
        script.forEach(output);

        // Copy the blurred output to a new bitmap
        Bitmap blurredBitmap = Bitmap.createBitmap(inputBitmap.getWidth(), inputBitmap.getHeight(), inputBitmap.getConfig());
        output.copyTo(blurredBitmap);

        // Clean up resources
        input.destroy();
        output.destroy();
        script.destroy();
        renderScript.destroy();

        return blurredBitmap;
    }
}
