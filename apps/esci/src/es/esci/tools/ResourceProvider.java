/*
 * Created on 13 janv. 2012
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.tools;

import java.io.File;
import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.io.FileUtils;
import org.apache.solr.common.cloud.SolrZkClient;
import org.apache.zookeeper.KeeperException;

import es.cls.core.clsStaticData;

/**
 *
 * This filter is used to load resources (*.js, *.css, etc.) from the EverSuite workspace if it is defined and if the file
 * is found, otherwise it chains towards the default provider
 */
public class ResourceProvider implements Filter {
    private String[] prefixes;

    /* (non-Javadoc)
     * @see javax.servlet.Filter#destroy()
     */
    @Override
    public void destroy() {
    }

    /* (non-Javadoc)
     * @see javax.servlet.Filter#doFilter(javax.servlet.ServletRequest, javax.servlet.ServletResponse, javax.servlet.FilterChain)
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String workspace = clsStaticData.getParamString(clsStaticData.SDPARAM_CORE_ES_WORKSPACE).replace('\\', '/');
        String useDBStore = clsStaticData.getParamString("esci.indexScriptsIntoDB", "false");
        String indexName = req.getParameter("escaScript");        // for ES-CA script files
        String charset = req.getParameter("charset");
        String trans = req.getParameter("trans");
        String content = null;
        if (indexName != null && indexName.length() > 0) {
            indexName = indexName.replaceAll("/", "");
            String solrHome = clsStaticData.getParamString("esci.solr.home");
            if (solrHome.length() > 0) {
                String[] servletPathParts = req.getServletPath().split("/");
                String path = solrHome + "/" + indexName + "/conf/" + servletPathParts[servletPathParts.length - 1];
                File file = new File(path);
                if (file.exists()) {
                    content = readFromFile(file, charset, resp);
                }
                else {
                    String lbhttp = clsStaticData.getParamString("esci.http.servers");
                    if (lbhttp == null || lbhttp.length() == 0) {
                        String zkHost = clsStaticData.getParamString("esci.zookeeper");
                        SolrZkClient zkClient = new SolrZkClient(zkHost, 10000);
                        try {
                            content = new String(zkClient.getData("/configs/" + indexName + "/" + servletPathParts[servletPathParts.length - 1], null, null, true));
                        }
                        catch (KeeperException | InterruptedException e) {
                            clsStaticData.tra.warn(e);
                        } 
                        finally {
                            zkClient.close();
                        }
                    }
                }
                if (content == null) {
                    path = req.getServletPath();
                    content = ResourceManager.getFromDB(path);
                }
            }
        }
        if (workspace.length() > 0 && (content == null || content.length() == 0)) {
            String path = req.getServletPath();
            if (prefixes != null && prefixes.length > 0 && useDBStore.equals("true")) {
                for (String prefix : prefixes) {
                    if (path.startsWith(prefix)) {
                        content = ResourceManager.getFromDB(path);
                        break;
                    }
                }
            }
            if (content == null || content.length() == 0) {
                File file = ResourceManager.getFile(req.getServletPath());
                String filePath = file.getAbsolutePath().replace('\\', '/');
                if (filePath.startsWith(workspace)) {
                    content = readFromFile(file, charset, resp);
                }                
            }
        }
        
        if (content != null && content.length() > 0) {
            if (trans != null && trans.equals("json") && indexName != null) {
                LabelTranslator translator = new LabelTranslator();
                content = translator.translateContent(content);
            }
            
            if (req.getServletPath().toLowerCase().endsWith(".js")) {
                resp.setContentType("text/javascript");
            }
            resp.getWriter().print(content);
        } else {
            chain.doFilter(request, response);
        }
    }

    private String readFromFile(File file, String charset, HttpServletResponse resp) throws IOException {
        String content = null;
        if (charset != null && charset.length() > 0) {
            content = FileUtils.readFileToString(file, charset);
            if (content != null) {
                resp.setCharacterEncoding(charset);
            }
        } else { 
            content = FileUtils.readFileToString(file);
        }
        return content;
    }
    
    /* (non-Javadoc)
     * @see javax.servlet.Filter#init(javax.servlet.FilterConfig)
     */
    @Override
    public void init(FilterConfig config) throws ServletException {
        String prefixParam = config.getInitParameter("prefix-for-db");
        if (prefixParam != null && prefixParam.length() > 0) {
            prefixes = prefixParam.split(",");
        }
    }

}
