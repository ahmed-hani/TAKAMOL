package es.cls.ais.tools.render;

import java.io.File;
import java.io.FileOutputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.media.jai.PlanarImage;

import org.jdom.Element;

import es.cls.ais.aisJai;
import es.cls.ais.tiff.IPageMerger;
import es.cls.ais.tiff.aisTiffMerger;
import es.cls.core.clsStaticData;


public class RenderChain extends LinkedHashMap<String, IRenderTool> {
    
    private static Map<String, Class<? extends IRenderTool>> known = null;

    static {
        known = new LinkedHashMap<String, Class<? extends IRenderTool>>();
        known.put( new RenderResize().getName(), RenderResize.class);
        known.put( new RenderBlur().getName(),  RenderBlur.class);
        known.put( new RenderCopyright().getName(),  RenderCopyright.class);
        known.put( new RenderGrey().getName(),  RenderGrey.class);
    }
    public static RenderChain Instance(Element conf) {
        RenderChain r = new RenderChain();
        List<Element> renderL = conf.getChildren("render");
        for (Element render : renderL) {
            String name = render.getAttributeValue("name");
            for( String rname : known.keySet()) {
                if (rname.equalsIgnoreCase(name)) {
                    try {
                        r.addRenderer(known.get(rname).newInstance().init(render));
                    } catch (InstantiationException e) {
                        clsStaticData.tra.error(e.getMessage(),e);
                    } catch (IllegalAccessException e) {
                        clsStaticData.tra.error(e.getMessage(),e);
                    }
                }
            }
        }
        return r;
    }
    
    private RenderChain() {
    }

    private void addRenderer(IRenderTool rend) {
        put(rend.getName(), rend);
    }

    public PlanarImage render (PlanarImage src) {
        for(IRenderTool r : values()) {
            src = r.render(src);
        }
        return src;
    }
    
    public File renderTo( File src, File dest) throws Exception {
        File ret = dest;
        aisJai jai = new aisJai();
        jai.loadFromFile(src.getCanonicalPath(), 1);
        int maxPage = jai.getMaxPage();
        Vector<String> v = new Vector<String>();

        if (maxPage == 1) {
            PlanarImage im = jai.getPicture();
            im = render(im);
            jai.setPicture(im);
            if (dest.isDirectory()) {
                ret = new File(dest +"/"+src.getName()+".jpg");
            }
            else {
                ret = new File(dest.getCanonicalPath()+".jpg");
            }
            jai.writePictureToFile(ret.getCanonicalPath(), "jpeg");//jai.getFormat());
        }
        else {
            for (int i = 1; i <= maxPage;i++) {
                jai.loadFromFile(src.getCanonicalPath(), i);
                PlanarImage im = jai.getPicture();
                im = render(im);
                jai.setPicture(im);
                if (dest.isDirectory()) {
                    ret = new File(dest +"/"+src.getName()+"_"+i+".jpg");
                }
                else {
                    ret = new File(dest.getCanonicalPath()+"_"+i+".jpg");
                }
                jai.writePictureToFile(ret.getCanonicalPath(), "jpeg");//jai.getFormat());
                v.add(ret.getCanonicalPath());
            }
            
            if (dest.isDirectory()) {
                ret = new File(dest +"/"+src.getName()+".tiff");
            }
            else {
                ret = new File(dest.getCanonicalPath()+".tiff");
            }
            FileOutputStream outT = new FileOutputStream(ret.getCanonicalPath());
            
            IPageMerger atm = new aisTiffMerger();

            for (int i = 0; i < v.size(); i++) {
                atm.addUri(v.get(i));
            }
            atm.merge(outT);
            for (int i = 0; i < v.size(); i++) {
                File f = new File(v.get(i));
                f.delete();
            }
        }
        
        return ret;
    }
}
