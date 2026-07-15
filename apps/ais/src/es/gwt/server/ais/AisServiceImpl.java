// 
// Decompiled by Procyon v0.5.30
// 

package es.gwt.server.ais;

import javax.imageio.stream.ImageInputStream;
import java.nio.file.DirectoryStream;
import com.google.common.base.Charsets;
import javax.imageio.ImageReader;
import javax.imageio.ImageIO;
import es.cls.core.tools.Base64String;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Paths;
import com.google.gson.Gson;
import java.io.OutputStream;
import es.cls.img.rendering.DocumentNotReadyForThisOperationException;
import es.gwt.shared.ais.Transformations;
import es.cls.core.clsMessage;
import es.gwt.shared.ihm.exceptions.GWTException;
import es.cls.img.rendered.RenderedDocument;
import java.util.Iterator;
import es.gwt.shared.ais.Page;
import es.cls.ais.RenderingEngineHelper;
import es.cls.img.rendering.DocumentNotFoundException;
import es.cls.img.rendered.RenderedPage;
import es.cls.img.tools.tool.Tool;
import java.awt.image.BufferedImage;
import java.util.Map;
import es.cls.img.tools.reader.PreProcessImage;
import es.cls.doc.ESDocAPI;
import es.cls.core.db.TableDesc;
import es.cls.img.rendering.Engine;
import es.cls.core.service.ServiceImpl;
import java.util.HashMap;
import es.gwt.shared.ais.Annotation;
import java.util.ArrayList;
import es.gwt.server.ais.annot.APIAnnot;
import es.gwt.shared.ais.Document;
import es.cls.core.security.right.RightManager;
import es.gwt.shared.ihm.rights.IAction;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.Actor;
import es.cls.core.session.CurrentESSession;
import es.gwt.shared.ais.AisRights;
import es.gwt.shared.ihm.rights.IRights;
import es.cls.uri.ESURI;
import es.cls.core.clsStaticData;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.URISolver;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;
import es.gwt.shared.ais.Stamp;
import java.util.List;
import es.gwt.client.ais.AisService;
import com.google.gwt.user.server.rpc.RemoteServiceServlet;

public class AisServiceImpl extends RemoteServiceServlet implements AisService
{
    static final List<Stamp> stamps;
    static final int STAMPS_LIMIT = 10;
    static final int STAMPS_MAXSIZE = 200;
    static final String STAMPS_TEMPLATE = "apps/ais/templates/gwt/stamps/image.html";
    static final String STAMPS_SUBFOLDER_DEFAULT = "apps/ais/stamps";
    
    protected boolean shouldCompressResponse(final HttpServletRequest request, final HttpServletResponse response, final String responsePayload) {
        return false;
    }
    
    public static String getCleanKey(final String uri) {
        String ret = uri;
        try {
            final ESURI esuri = URISolver.resolve(uri);
            if (esuri instanceof GETDOCS) {
                ret = getCleanKey((GETDOCS)esuri);
            }
        }
        catch (Exception e2) {
            clsStaticData.tra.error((Object)e2.getMessage(), (Throwable)e2);
        }
        return ret;
    }
    
    public static String getCleanKey(final GETDOCS getdocs) {
        return getdocs.getPartDocMap() + "." + getdocs.getPartElement();
    }
    
    public IRights getAisRights() {
        final AisRights mmr = new AisRights();
        boolean hasRight = false;
        try {
            final es.cls.ais.AisService aisS = es.cls.ais.AisService.getInstance();
            final RightManager rightManager = aisS.getRightManager((String)null);
            final Actor actor = new Actor("user", CurrentESSession.getUserCode());
            final RightItem right = new RightItem(aisS.getServiceName(), "VIEWER.ANNOTATE");
            hasRight = rightManager.isActorRightTrue(actor, right);
        }
        catch (Exception e) {
            clsStaticData.tra.error((Object)"", (Throwable)e);
        }
        mmr.setRight((IAction)AisRights.Action.ANNOTATE, hasRight);
        return (IRights)mmr;
    }
    
    public Document getDocument(String uri, final String dbname, final String tablename) throws GWTException {
        uri = URISolver.decodeURI(uri);
        final Document document = new Document(uri);
        try {
            final APIAnnot aa = new APIAnnot();
            final List<Annotation> annots = aa.list(document);
            final List<Annotation> annotsFiltered = new ArrayList<Annotation>();
            int bookmarkIndex = 0;
            final Map<Integer, List<String>> pTransform = new HashMap<Integer, List<String>>();
            if (annots != null && es.cls.ais.AisService.getInstance().hasUserRight((String)null, (Enum)Rights.Viewer.ANNOTATE)) {
                for (final Annotation annot : annots) {
                    if ((annot.getType() == Annotation.Type.BOOKMARK || annot.getType() == Annotation.Type.RULER) && annot.getUsercode().equals(CurrentESSession.getUserCode())) {
                        bookmarkIndex = annot.getPageIndex();
                    }
                    if (annot.getType() == Annotation.Type.PAGE_TRANSFORM) {
                        final List<String> pageTransform = annot.getPropertyList("transform");
                        if (pageTransform == null) {
                            continue;
                        }
                        pTransform.put(annot.getPageIndex(), pageTransform);
                    }
                    else {
                        if (annot.getType() == Annotation.Type.SKETCH) {
                            continue;
                        }
                        annotsFiltered.add(annot);
                    }
                }
            }
            final String sRenderingEngineRoot = ((ServiceImpl)clsStaticData._serviceManager.getService("ais")).getParamValue("RenderingEngineRoot", "/tmp/RenderingEngine");
            String key = uri;
            RenderedDocument rd = null;
            final Engine e = new Engine(sRenderingEngineRoot);
            final ESURI esuri = URISolver.resolve(uri);
            if (esuri instanceof GETDOCS) {
                final GETDOCS getdocs = (GETDOCS)esuri;
                ESDocAPI docapi = null;
                if (dbname != null && tablename != null) {
                    docapi = new ESDocAPI(uri, new TableDesc(dbname, tablename));
                }
                else {
                    docapi = new ESDocAPI(getdocs);
                }
                docapi.getId();
                key = getdocs.getPartDocMap() + "." + getdocs.getPartElement();
                try {
                    rd = e.getDocument(key);
                }
                catch (DocumentNotFoundException ex) {
                    rd = e.addDocumentAsync(key, getdocs.getFileObject(), bookmarkIndex, new PreProcessImage() {
                        @Override
                        public BufferedImage process(final int page, final BufferedImage source) {
                            BufferedImage ret = source;
                            final List<String> pageTransform = pTransform.get(page);
                            if (pageTransform != null) {
                                ret = Tool.applyTransform(ret, pageTransform);
                            }
                            return ret;
                        }
                        
                        @Override
                        public void updateRenderedPage(final int pageNumber, final RenderedPage page) {
                            final List<String> pageTransform = pTransform.get(pageNumber);
                            page.setPageTransform(pageTransform);
                        }
                    });
                }
            }
            else {
                rd = e.getDocument(uri);
            }
            if (rd != null) {
                if (rd.underConstruction) {
                    for (int pc = 0; pc < rd.getPageCount(); ++pc) {
                        final RenderedPage rp = rd.getPage(pc + 1);
                        if (rp != null) {
                            final Page p = new Page(RenderingEngineHelper.getPageUrl(uri, rp.getNumber(), false), RenderingEngineHelper.getThumbnailUrl(uri, rp.getNumber(), false, true), rp.getWidth(), rp.getHeight());
                            document.addPage(p);
                        }
                        else {
                            final Page p = new Page(RenderingEngineHelper.getPageUrl(uri, pc + 1, true), RenderingEngineHelper.getThumbnailUrl(uri, pc + 1, true, true), 768, 1024);
                            p.setTemporary(true);
                            document.addPage(p);
                        }
                    }
                }
                else {
                    for (int pc = 0; pc < rd.getPageCount(); ++pc) {
                        final RenderedPage rp = rd.getPage(pc + 1);
                        if (rp != null) {
                            final Page p = new Page(RenderingEngineHelper.getPageUrl(uri, rp.getNumber(), false), RenderingEngineHelper.getThumbnailUrl(uri, rp.getNumber(), false, true), rp.getWidth(), rp.getHeight());
                            document.addPage(p);
                        }
                    }
                }
            }
            document.addAllAnnotations(annotsFiltered, CurrentESSession.getUserCode());
            final Page bp = document.getPage(bookmarkIndex);
            document.setBookMarkedPage(bp);
        }
        catch (Exception e2) {
            this.throwGWTException(e2);
        }
        return document;
    }
    
    private void throwGWTException(final Throwable e) throws GWTException {
        clsStaticData.tra.error((Object)e.getLocalizedMessage(), e);
        final String msg = new clsMessage().decideMessageToDisplay(e.getLocalizedMessage());
        throw new GWTException(msg);
    }
    
    public Page getPage(final Document doc, final Page page, final Transformations withTransformation) throws GWTException {
        try {
            final String sRenderingEngineRoot = ((ServiceImpl)clsStaticData._serviceManager.getService("ais")).getParamValue("RenderingEngineRoot", "/tmp/RenderingEngine");
            final Engine eng = new Engine(sRenderingEngineRoot);
            final int numPage = page.getIndex() + 1;
            final String uri = RenderingEngineHelper.getCleanKey(doc.getUri());
            RenderedDocument rd = eng.getDocument(uri);
            final boolean exists = eng.waitForPageCreated(rd.getRef(), numPage, 5000L);
            page.setTemporary(!exists);
            if (!exists) {
                final String newUri = RenderingEngineHelper.getPageUrl(uri, page.getIndex(), true);
                page.setUri(newUri);
            }
            else {
                RenderedPage rp = rd.getPage(numPage);
                if (rp != null) {
                    if (withTransformation != Transformations.none) {
                        if (rd.isUnderConstruction()) {
                            throw new DocumentNotReadyForThisOperationException(doc.getUri());
                        }
                        final APIAnnot aa = new APIAnnot();
                        boolean isNew = false;
                        Annotation ann = aa.getPageTransform(doc, numPage);
                        if (ann == null) {
                            isNew = true;
                            ann = new Annotation(numPage, "", Annotation.Type.PAGE_TRANSFORM);
                        }
                        List<String> pageTransform = null;
                        switch (withTransformation) {
                            case rotation_90:
                            case rotation_180:
                            case rotation_270: {
                                pageTransform = eng.rotatePage(uri, numPage, withTransformation.getQuadrants() * 90, null);
                                break;
                            }
                            default: {
                                pageTransform = eng.flipPage(uri, numPage, withTransformation.toString(), null);
                                break;
                            }
                        }
                        rd = eng.getDocument(uri);
                        rp = rd.getPage(numPage);
                        ann.setPropertyList("transform", pageTransform);
                        if (isNew) {
                            if (!pageTransform.isEmpty()) {
                                aa.insert(doc, ann);
                            }
                        }
                        else if (!pageTransform.isEmpty()) {
                            aa.update(doc, ann);
                        }
                        else {
                            aa.delete(ann);
                        }
                    }
                    page.setWidth(rp.getWidth());
                    page.setHeight(rp.getHeight());
                    String newUri2 = RenderingEngineHelper.getPageUrl(uri, page.getIndex() + 1, false);
                    if (rp.getPageTransform() != null) {
                        final Gson gson = new Gson();
                        final String json = gson.toJson((Object)rp.getPageTransform());
                        newUri2 = newUri2 + "&transforms=" + json;
                    }
                    page.setUri(newUri2);
                    newUri2 = RenderingEngineHelper.getThumbnailUrl(uri, page.getIndex() + 1, false, true);
                    page.setThumbUri(newUri2);
                }
            }
        }
        catch (Exception e) {
            this.throwGWTException(e);
        }
        return page;
    }
    
    public Document insertAnnotation(final Document document, final Annotation annot) throws GWTException {
        try {
            es.cls.ais.AisService.getInstance().checkUserRight((String)null, (Enum)Rights.Viewer.ANNOTATE);
            final APIAnnot aa = new APIAnnot();
            aa.insert(document, annot);
            document.getCurrentPage().setCurrentAnnotation(annot);
            return document;
        }
        catch (Exception e) {
            clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
            throw new GWTException((Throwable)e);
        }
    }
    
    public Annotation updateAnnotation(final Document document, final Annotation annot, final boolean changeOwner) throws GWTException {
        try {
            es.cls.ais.AisService.getInstance().checkUserRight((String)null, (Enum)Rights.Viewer.ANNOTATE);
            final APIAnnot aa = new APIAnnot();
            if (changeOwner) {
                annot.setUsercode(CurrentESSession.getUserCode());
            }
            aa.update(document, annot);
        }
        catch (Exception e) {
            this.throwGWTException(e);
        }
        return annot;
    }
    
    public Annotation deleteAnnotation(final Annotation annot) throws GWTException {
        try {
            es.cls.ais.AisService.getInstance().checkUserRight((String)null, (Enum)Rights.Viewer.ANNOTATE);
            final APIAnnot aa = new APIAnnot();
            aa.delete(annot);
        }
        catch (Exception e) {
            this.throwGWTException(e);
        }
        return annot;
    }
    
    public List<Stamp> getStamps() throws GWTException {
        return AisServiceImpl.stamps;
    }
    
    private static List<Stamp> loadStamps() {
        final List<Stamp> stamps = new ArrayList<Stamp>();
        final Path root = Paths.get(clsStaticData.getDocPrefixPath(), new String[0]);
        final es.cls.ais.AisService aisS = es.cls.ais.AisService.getInstance();
        final String subFolder = aisS.getParamValue("AisStampsDirectory", "apps/ais/stamps");
        final Path stampsFolder = root.resolve(subFolder);
        final Path template = root.resolve("apps/ais/templates/gwt/stamps/image.html");
        int nbStamps = 0;
        int nbFiles = 0;
        if (Files.isDirectory(stampsFolder, new LinkOption[0])) {
            try (final DirectoryStream<Path> stream = Files.newDirectoryStream(stampsFolder)) {
                for (final Path entry : stream) {
                    final String type = Files.probeContentType(entry);
                    if (type != null) {
                        ++nbFiles;
                        if (type.contains("image")) {
                            final long size = Files.size(entry);
                            if (size / 1024.0 < 200.0) {
                                ImageInputStream in = null;
                                try {
                                    if (stamps.size() >= 10) {
                                        continue;
                                    }
                                    final byte[] bytes = Files.readAllBytes(entry);
                                    final Base64String base64 = new Base64String(bytes);
                                    in = ImageIO.createImageInputStream(entry.toFile());
                                    int width = 0;
                                    int height = 0;
                                    final Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
                                    if (readers.hasNext()) {
                                        final ImageReader reader = readers.next();
                                        try {
                                            reader.setInput(in);
                                            width = reader.getWidth(0);
                                            height = reader.getHeight(0);
                                        }
                                        finally {
                                            reader.dispose();
                                        }
                                    }
                                    final HashMap<String, String> props = new HashMap<String, String>();
                                    props.put(Stamp.Properties.DATA.name(), base64.toString());
                                    props.put(Stamp.Properties.TEMPLATE.name(), "apps/ais/templates/gwt/stamps/image.html");
                                    final List<String> lines = Files.readAllLines(template, Charsets.UTF_8);
                                    final StringBuilder sb = new StringBuilder();
                                    for (final String line : lines) {
                                        sb.append(line);
                                    }
                                    props.put(Stamp.Properties.TEMPLATE_DATA.name(), sb.toString());
                                    props.put(Stamp.Properties.TYPE.name(), type);
                                    props.put(Stamp.Properties.ID.name(), entry.getFileName().toString());
                                    final Stamp stamp = new Stamp(props, height, width);
                                    stamps.add(stamp);
                                    ++nbStamps;
                                }
                                catch (Exception e) {
                                    clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
                                }
                                finally {
                                    if (in != null) {
                                        in.close();
                                    }
                                }
                            }
                            else {
                                clsStaticData.tra.warn((Object)clsMessage.buildMessageString("AisWarnOversize", (Object[])new String[] { entry.getFileName().toString() }));
                            }
                        }
                        else {
                            clsStaticData.tra.warn((Object)clsMessage.buildMessageString("AisWarnBadFormat", (Object[])new String[] { entry.getFileName().toString() }));
                        }
                    }
                }
                clsStaticData.tra.info((Object)clsMessage.buildMessageString("AisInfoFilesLoaded", (Object[])new Integer[] { nbFiles, nbStamps }));
            }
            catch (Exception e2) {
                clsStaticData.tra.error((Object)e2.getMessage(), (Throwable)e2);
            }
        }
        else {
            clsStaticData.tra.warn((Object)clsMessage.buildMessageString("AisWarnNoStampFolder", new Object[0]));
        }
        return stamps;
    }
    
    static {
        stamps = loadStamps();
    }
    
    public static final class Rights
    {
        public enum Viewer
        {
            ANNOTATE;
            
            @Override
            public String toString() {
                return "VIEWER." + super.toString();
            }
        }
    }
}
