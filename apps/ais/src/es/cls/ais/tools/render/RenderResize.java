package es.cls.ais.tools.render;

import java.awt.RenderingHints;
import java.awt.image.ColorModel;
import java.awt.image.renderable.ParameterBlock;

import javax.media.jai.BorderExtender;
import javax.media.jai.Interpolation;
import javax.media.jai.JAI;
import javax.media.jai.PlanarImage;

import org.jdom.Element;

public class RenderResize implements IRenderTool {

    public static final String NAME = "resize";
    private int smax = 0;
    
    
    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public IRenderTool init(Element conf) {
        Element el = conf.getChild("max");
        if (el != null) {
            smax = Integer.parseInt(el.getTextTrim());
        }
        return this;
    }

    @Override
    public PlanarImage render(PlanarImage src) {
        if (smax == 0) {
            return src;
        }
        return resize(src, smax);
    }

    @Override
    public String toString() {
        return NAME + " ("+smax+")";
    }
    
    
    public PlanarImage resize(PlanarImage src, int maxSizeWanted) {
        int maxSize = 0;

        if (src.getWidth() > src.getHeight()) {
            maxSize = src.getWidth();
        } else {
            maxSize = src.getHeight();
        }
        while (maxSizeWanted * 2 < maxSize - 1) {
            src = divideAndGetPicture( src, 50);
            if (src.getWidth() > src.getHeight()) {
                maxSize = src.getWidth();
            } else {
                maxSize = src.getHeight();
            }
        }

        src = resizeAndGetPicture( src, maxSizeWanted);

        return src;
    }

    
    
    private PlanarImage resizeAndGetPicture(PlanarImage src, int maxWidth) {
        ColorModel c = src.getColorModel();

        int height = src.getHeight();
        int width = src.getWidth();
        float ratio = 0.0F;

        if (height > width) {
            ratio =  ((float) maxWidth /  (float) height);
        } else {
            ratio =  ((float) maxWidth / (float) width);
        }

        if (ratio == 1F) 
            return src;

        float xscale =  ratio;
        float yscale =   ratio;
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        pb.addSource(src);
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);

        if (c.getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_NEAREST);
        }
        pb.add(interp);
        PlanarImage pic = JAI.create("scale", pb, null);
        return pic;
    }

    
    private PlanarImage divideAndGetPicture(PlanarImage src, float percent) {
        if (src == null || percent == 100)
            return src;
        ColorModel c = src.getColorModel();

        float xscale = (percent / 100F);
        float yscale = ( percent / 100F);
        Interpolation interp = null;

        ParameterBlock pb = new ParameterBlock();
        pb.addSource(src);
        pb.add(xscale);
        pb.add(yscale);
        pb.add(0.0F);
        pb.add(0.0F);
        RenderingHints hints = null;
        if (c.getPixelSize() != 1) {
            interp = Interpolation.getInstance(Interpolation.INTERP_BILINEAR);
            hints = new RenderingHints(JAI.KEY_BORDER_EXTENDER,BorderExtender.createInstance(BorderExtender.BORDER_ZERO));
            hints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            hints.put(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            hints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        }
        pb.add(interp);
        PlanarImage pic = JAI.create("scale", pb, hints);
        return pic;
    }

    
    
    
}
