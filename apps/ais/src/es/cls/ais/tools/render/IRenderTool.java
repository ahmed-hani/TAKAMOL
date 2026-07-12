package es.cls.ais.tools.render;

import javax.media.jai.PlanarImage;

import org.jdom.Element;

public interface IRenderTool {
    
    public String getName();
    public IRenderTool init(Element conf);
    public PlanarImage render(PlanarImage src);
    

}
