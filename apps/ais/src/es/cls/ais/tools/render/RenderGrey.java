package es.cls.ais.tools.render;

import java.awt.Transparency;
import java.awt.color.ColorSpace;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.renderable.ParameterBlock;

import javax.media.jai.JAI;
import javax.media.jai.PlanarImage;

import org.jdom.Element;

public class RenderGrey implements IRenderTool {

    public static final String NAME = "grey";
    
    
    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public IRenderTool init(Element conf) {
 //       smax = Integer.parseInt(conf.getChild("max").getTextTrim());
        return this;
    }

    @Override
    public PlanarImage render(PlanarImage src) {
        return grey(src);
    }

    @Override
    public String toString() {
        return NAME;
    }
    
   
    
    public PlanarImage grey(PlanarImage src) {
        ParameterBlock pb = new ParameterBlock();
        pb.addSource(src);
        ColorModel cm = 
            new ComponentColorModel(ColorSpace.getInstance(ColorSpace.CS_GRAY),
                                                              new int[] {8}, 
                                      false, 
                                          false, 
                                          Transparency.OPAQUE, 
                                          DataBuffer.TYPE_BYTE);
        pb.add(cm);
        PlanarImage dst = JAI.create("ColorConvert", pb);
        
        return dst;
//        
//        BufferedImage image = new BufferedImage(src.getWidth(), src.getHeight(),  
//                                                BufferedImage.TYPE_BYTE_GRAY);  
//                                            Graphics g = src.getGraphics();  
//                                            g.drawImage(src.getAsBufferedImage(), 0, 0, null);  
//                                            g.dispose();
//        return PlanarImage.wrapRenderedImage(image);
    }
    
//                                            
//                                          
//        if (src.getColorModel().getPixelSize() != 1) {
//            double[][] matrix = { { 0.3D, 0.59D, 0.11D, 0D }
//            };
//            ParameterBlock pb = new ParameterBlock();
//            pb.addSource(src);
//            pb.add(matrix);
//            ret = JAI.create("BandCombine", pb, null);
//        }
//        else
//
//        {
//            if (src.getColorModel().getPixelSize() == 1) {
//                // Image en 1 bit par pixel
//                byte[][] lut = new byte[3][256];
//                for (int i = 0; i < 256; i++) {
//                    lut[0][i] = (byte) (i);
//                    lut[1][i] = (byte) (i);
//                    lut[2][i] = (byte) (i);
//                }
//                lut[0][0] = (byte) 255;
//                lut[1][0] = (byte) 255;
//                lut[2][0] = (byte) 255;
//
//                LookupTableJAI lookup = new LookupTableJAI(lut);
//                ParameterBlock pblookup = new ParameterBlock();
//                pblookup.addSource(src);
//                pblookup.add(lookup);
//                ret = JAI.create("lookup", pblookup, null);
//
//                ParameterBlock pb = new ParameterBlock();
//
//                ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);
//                ColorModel cm =
//                    new ComponentColorModel(
//                                            cs,
//                                            new int[] { 8 },
//                                            false,
//                                            false,
//                                            Transparency.OPAQUE,
//                                            DataBuffer.TYPE_BYTE);
//
//
//                pb.addSource(ret);
//                pb.add(cm);
//                int numBands = cs.getNumComponents();        
//                //Set up the band offsets for the Sample Model.        
//                int[] bandOffsets = new int[numBands];        
//                for (int i = 0; i < numBands; i++) {
//                    bandOffsets[i] = numBands - 1 - i;        
//                }
//                //Create pixel and scanline strides.
//                int pixelStride = numBands;        
//                int scanlineStride = numBands * src.getWidth();        
//                //Create the sample model.        
//                java.awt.image.SampleModel sm = new java.awt.image.PixelInterleavedSampleModel(DataBuffer.TYPE_BYTE, src.getWidth(), src.getHeight(), 
//                                                                                               pixelStride, scanlineStride, bandOffsets);
//                ImageLayout layout = new ImageLayout();        
//                layout.setTileWidth(src.getWidth());        
//                layout.setTileHeight(src.getHeight());        
//                layout.setColorModel(cm);        
//                layout.setSampleModel(sm);       
//
//
//
//                //       Create RenderingHints for the ImageLayout.        
//                RenderingHints rh = new RenderingHints(JAI.KEY_IMAGE_LAYOUT, layout);        
//                //      Create the grayscale image using the ColorConvert operation.        
//                ret =  JAI.create("colorconvert", pb, rh);
//
//            }
//        }
//        return ret;


//    }

    
}
