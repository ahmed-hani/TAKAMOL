package es.cls.img.tools.tool;

import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.OutputStream;
import java.util.List;
import java.util.Vector;

import es.cls.img.Toolbox;
import es.cls.img.tools.tool.transform.ITransform;

/**
 * @author dch
 *
 * @param <T>
 */
public abstract class Tool<T> implements ITool<T> {

    public String defFormat;

    public String getDefFormat() {
        return defFormat;
    }

    public void setOutputFormat(String defFormat) {
        this.defFormat = defFormat;
    }

    Vector<File>     sources;

    Toolbox          Toolbox;

    List<ITransform> transformers;

    List<ITransform> transformers2;

    public Tool(File... originalImage) throws Exception {
        this();
        for (File f : originalImage) {
            sources.add(f);
        }
    }

    public Tool() throws Exception {
        sources = new Vector<>();
        Toolbox = new Toolbox();
        transformers = new Vector<>();
        transformers2 = new Vector<>();
        defFormat = "jpg";
    }

    @Override
    public abstract T process(Destination d) throws Exception;

    @Override
    public void addTransformOnOpen(ITransform transform) {
        transformers.add(transform);
    }

    @Override
    public void addTransformOnSave(ITransform transform) {
        transformers2.add(transform);
    }

    public BufferedImage readFile(File input, int page) throws Exception {
        BufferedImage bi = Toolbox.read(input, page);
        for (ITransform tr : transformers) {
            bi = tr.transform(input, page, bi);
        }
        return bi;
    }

    public void writeFile(File input, BufferedImage bi, String ext, OutputStream output)
            throws Exception {
        for (ITransform tr : transformers2) {
            bi = tr.transform(input, -1, bi);
        }
        Toolbox.write(bi, ext, output);
    }

    public static BufferedImage flipImage(BufferedImage image, String mode) {

        if ( "flip_vertical".equalsIgnoreCase(mode)) {
            AffineTransform tx = AffineTransform.getScaleInstance(1, -1);
            tx.translate(0, -image.getHeight(null));
            AffineTransformOp op = new AffineTransformOp(
                                                         tx,
                                                         AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
            image = op.filter(image, null);
        }
        if ( "flip_horizontal".equalsIgnoreCase(mode)) {
            AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
            tx.translate(-image.getWidth(null), 0);
            AffineTransformOp op = new AffineTransformOp(
                                                         tx,
                                                         AffineTransformOp.TYPE_NEAREST_NEIGHBOR);
            image = op.filter(image, null);
        }

        return image;
    }

    public static BufferedImage rotateImage(BufferedImage image, int quadrants) {
        int w0 = image.getWidth();
        int h0 = image.getHeight();
        int w1 = w0;
        int h1 = h0;
        int centerX = w0 / 2;
        int centerY = h0 / 2;

        if (quadrants % 2 == 1) {
            w1 = h0;
            h1 = w0;
        }

        if (quadrants % 4 == 1) {
            centerX = h0 / 2;
            centerY = h0 / 2;
        }
        else if (quadrants % 4 == 3) {
            centerX = w0 / 2;
            centerY = w0 / 2;
        }

        AffineTransform affineTransform = new AffineTransform();
        affineTransform.setToQuadrantRotation(quadrants, centerX, centerY);
        AffineTransformOp opRotated = new AffineTransformOp(
                                                            affineTransform,
                                                            AffineTransformOp.TYPE_BILINEAR);
        BufferedImage transformedImage = new BufferedImage(w1, h1, image.getType());
        transformedImage = opRotated.filter(image, transformedImage);

        return transformedImage;
    }


    /**
     * @param transformation
     * @param pageTransformation
     * @return add "transformation" to "pageTransformation" list and return the result factored 
     */
    public static List<String> transformationConcatenateAndFactorize(String transformation, List<String> pageTransformation) {
        int rot = 0;
        int progress = 1;
        boolean flipV = false;
        boolean flipH = false;

        if (pageTransformation != null) {
            for(String trans : pageTransformation) {
                switch (trans) {
                case "flip_vertical":
                    progress = -1 * progress;
                    flipV = ! flipV;
                    break;
                case "flip_horizontal":
                    progress = -1 * progress;
                    flipH = ! flipH;
                    break;
                case "rotation_90":
                    rot += 90 * progress;
                    break;
                case "rotation_180":
                    rot += 180 * progress;
                    break;
                case "rotation_270":
                    rot += 270 * progress;
                    break;
                }
            }

        }
        switch (transformation) {
        case "flip_vertical":
            progress = -1 * progress;
            flipV = !flipV;
            break;
        case "flip_horizontal":
            progress = -1 * progress;
            flipH = !flipH;
            break;
        case "rotation_90":
            rot += 90 * progress;
            break;
        case "rotation_180":
            rot += 180 * progress;
            break;
        case "rotation_270":
            rot += 270 * progress;
            break;
        } 
        
        if (flipV && flipH) {
            // two différents flip equals a 180° rotation
            rot += 180;
            flipV = false;
            flipH = false;
        }

        //rotation simplification
        Vector<String> ret = new Vector<>();
        while  (rot < 0) {
            rot += 360;
        }
        rot = rot % 360;
        
        // filling returned vector
        if (rot == 90) {
            ret.add("rotation_90");
        }
        else if (rot == 180) {
            ret.add("rotation_180");
        }
        else if (rot == 270) {
            ret.add("rotation_270");
        }
        if (flipV) {
            ret.add("flip_vertical");
        }
        if (flipH) {
            ret.add("flip_horizontal");
        }

        return ret;
    }


    public static BufferedImage applyTransform(BufferedImage image, List<String> pageTransform) {
        BufferedImage transformedImage = image;

        for(String trans : pageTransform) {
            switch (trans) {
            case "rotation_90":
                transformedImage = rotateImage(transformedImage, 1);
                break;
            case "rotation_180":
                transformedImage = rotateImage(transformedImage, 2);
                break;
            case "rotation_270":
                transformedImage = rotateImage(transformedImage, 3);
                break;
            default :
                transformedImage = flipImage(transformedImage, trans);
                break;
            }
        }

        return transformedImage;
    }

    public static void main(String[] args) {
        AffineTransform myt = new AffineTransform();
        myt.setToQuadrantRotation(1, 1050, 1500);
        AffineTransform myt2 = new AffineTransform();
        myt2.setToQuadrantRotation(3, 1050, 1500);
        double[] matrix = new double[6];
        myt.concatenate(myt2);
        myt.getMatrix(matrix);
        //        Tool.applyMatrix(null, matrix);
    }
}
