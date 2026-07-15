/*
 * Created on 3 sept. 2015
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package es.esci.admin;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.io.FileUtils;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrRequest.METHOD;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.impl.NoOpResponseParser;
import org.apache.solr.client.solrj.request.CollectionAdminRequest;
import org.apache.solr.client.solrj.request.QueryRequest;
import org.apache.solr.client.solrj.request.schema.SchemaRequest;
import org.apache.solr.client.solrj.response.schema.SchemaResponse;
import org.apache.solr.client.solrj.response.schema.SchemaResponse.UpdateResponse;
import org.apache.solr.common.cloud.SolrZkClient;
import org.apache.solr.common.cloud.ZkConfigManager;
import org.apache.solr.common.util.NamedList;
import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import es.cls.bam.bamTools;
import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.fs.clsFileSystem;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.sis.BamActionsSIS;
import es.esci.tools.ResourceManager;
import es.esci.tools.SolrClientFactory;
import es.esci.tools.SolrClientFactory.ROLES;
import es.esci.trends.Trends;

public class SolrCloudAdmin {

    
    private String solrHome      = clsStaticData.getParamString("esci.solr.home");

    public static void main(String[] args) {
        SolrCloudAdmin test = new SolrCloudAdmin();
        test.getCollectionList();
    }

    public SolrCloudAdmin() {
        /*
         * Default constructor 
         */
    }

    private void closeClient(SolrClient client) {
        try {
            client.close();
        }
        catch (IOException e) {
            clsStaticData.tra.error(e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<CollectionName> getCollectionList() {
        List<CollectionName> cols = new ArrayList<>();
        SolrClient client = SolrClientFactory.getClient();
        try {
            CollectionAdminRequest.List listReq = new CollectionAdminRequest.List();
            SolrClientFactory.setBasicAuthCredentials(listReq, ROLES.Admin);
            NamedList<Object> nmList = client.request(listReq);
            List<String> list = (List<String>) nmList.get("collections");
            for (String col : list) {
                cols.add(new CollectionName(col));
            }

        }
        catch (SolrServerException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
        return cols;
    }

    private void copyModelFile(String collName, String suffix) throws IOException {
        File infile = new File(clsStaticData.getServerPath("apps/esci/ui/js/model" + suffix + ".js"));
        File outDir = new File(solrHome + "/" + collName + "/conf");
        if (!outDir.exists()) {
            outDir.mkdirs();
        }
        File outfile = new File(outDir, collName + suffix + ".js");
        outfile.createNewFile();
        clsFileSystem.copyFile(infile, outfile);
        String fileContent = FileUtils.readFileToString(outfile);
        zkPutFile(collName, outfile.getName(), fileContent);
    }
    
    private void zkPutFile(String collName, String fileName, String content) {
        String path = "/configs/" + collName + "/" + fileName;
        SolrZkClient zkClient = new SolrZkClient(SolrClientFactory.zkHost, 10000);
        try {
            if (zkClient.exists(path, true)) {
                zkClient.setData(path, content.getBytes(), true);
            }
            else {
                zkClient.create(path, content.getBytes(), CreateMode.PERSISTENT, true);
            }
        }
        catch (KeeperException | InterruptedException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            zkClient.close();
        }

    }

    private void uploadConfigModel(CloudSolrClient client, String confName, String collName) throws IOException {
        String confPath = clsStaticData.getServerPath("apps/esci/conf/solr/" + confName);
        Path path = FileSystems.getDefault().getPath(confPath);
        client.uploadConfig(path, collName);
        try {
            Thread.sleep(500);
        }
        catch (InterruptedException e) {
            clsStaticData.tra.error(e);
        }
    }

    public void downloadConfig(String collName) {
        String confPath = solrHome + "/" + collName + "/conf-copy";
        // File confDir = new File(confPath);
        // if (confDir.exists()) {
        // confDir.mkdirs();
        // }
        Path path = FileSystems.getDefault().getPath(confPath);
        SolrClient client = new CloudSolrClient(SolrClientFactory.zkHost);
        try {
            ((CloudSolrClient) client).downloadConfig(collName, path);
            Thread.sleep(500);
        }
        catch (InterruptedException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
    }

    public void uploadConfig(String collName) {
        String confPath = solrHome + "/" + collName + "/conf-copy";
        Path path = FileSystems.getDefault().getPath(confPath);
        SolrClient client = new CloudSolrClient(SolrClientFactory.zkHost);
        try {
            ((CloudSolrClient) client).uploadConfig(path, collName);
            Thread.sleep(500);
        }
        catch (InterruptedException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
    }

    public List<CollectionName> addCollection(String name, String confName, int numShards, int repFactor, int maxShardsPerNode) {
        SolrClient client = SolrClientFactory.getClient();
        try {
            // upload the model config
            if (client instanceof CloudSolrClient) {
                uploadConfigModel((CloudSolrClient) client, confName, name);
            }

            // create the collection
            CollectionAdminRequest.Create createReq = new CollectionAdminRequest.Create();
            SolrClientFactory.setBasicAuthCredentials(createReq, ROLES.Admin);
            createReq.setCollectionName(name);
            createReq.setConfigName(name);
            createReq.setNumShards(numShards);
            createReq.setReplicationFactor(repFactor);
            createReq.setMaxShardsPerNode(maxShardsPerNode);
            createReq.process(client);

            // create collection js files
            copyModelFile(name, "");
            copyModelFile(name, "-esfct");
            
            // create an entry in CSFTPAR
            IndexManager indexManager = new IndexManager();
            indexManager.addIndex(name);

        }
        catch (Exception e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
        return getCollectionList();
    }

    public void deleteCollection(String collNames) {
        SolrClient client = SolrClientFactory.getClient();
        CollectionAdminRequest.Delete deleteReq = new CollectionAdminRequest.Delete();
        SolrClientFactory.setBasicAuthCredentials(deleteReq, ROLES.Admin);
        try {
            String[] names = collNames.split(",");
            for (String name : names) {
                deleteReq.setCollectionName(name);
                deleteReq.process(client);
                SolrZkClient zkClient = new SolrZkClient(SolrClientFactory.zkHost, 10000);
                ZkConfigManager configManager = new ZkConfigManager(zkClient);
                configManager.deleteConfigDir(name);
                zkClient.close();
                File dir = new File(solrHome, name);
                if (dir.exists()) {
                    FileUtils.deleteDirectory(dir);
                }
            }
        }
        catch (SolrServerException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
    }

    public String getSchema(String name) {
        String resp = null;
        SolrClient client = SolrClientFactory.getClient();
        try {
            SchemaRequest request = new SchemaRequest();
            SolrClientFactory.setBasicAuthCredentials(request, ROLES.Admin);
            request.setMethod(METHOD.GET);
            SchemaResponse response = request.process(client, name);
            Gson gson = new Gson();
            resp = gson.toJson(response.getSchemaRepresentation());
        }
        catch (SolrServerException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
        return resp;
    }

    private void prepAddFields(List<SchemaRequest.Update> list, JSONObject jso) throws JSONException {
        if (jso.has("add-field")) {
            JSONArray fields = jso.getJSONArray("add-field");
            for (int i = 0; i < fields.length(); i++) {
                String fieldString = fields.getString(i);
                Map<String, Object> field = new Gson().fromJson(fieldString, new TypeToken<HashMap<String, Object>>() {
                }.getType());
                SchemaRequest.Update update = new SchemaRequest.AddField(field);
                list.add(update);
            }
        }
    }

    private void prepReplaceFields(List<SchemaRequest.Update> list, JSONObject jso) throws JSONException {
        if (jso.has("replace-field")) {
            JSONArray fields = jso.getJSONArray("replace-field");
            for (int i = 0; i < fields.length(); i++) {
                String fieldString = fields.getString(i);
                Map<String, Object> field = new Gson().fromJson(fieldString, new TypeToken<HashMap<String, Object>>() {
                }.getType());
                SchemaRequest.Update update = new SchemaRequest.ReplaceField(field);
                list.add(update);
            }
        }
    }

    private void prepDeleteFields(List<SchemaRequest.Update> list, JSONObject jso) throws JSONException {
        if (jso.has("delete-field")) {
            JSONArray fields = jso.getJSONArray("delete-field");
            for (int i = 0; i < fields.length(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String name = field.getString("name");
                SchemaRequest.Update update = new SchemaRequest.DeleteField(name);
                list.add(update);
            }
        }
    }

    private void prepAddCopyFields(List<SchemaRequest.Update> list, JSONObject jso) throws JSONException {
        if (jso.has("add-copy-field")) {
            JSONArray fields = jso.getJSONArray("add-copy-field");
            for (int i = 0; i < fields.length(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String source = field.getString("source");
                String dest = field.getString("dest");
                List<String> destList = new ArrayList<>();
                destList.add(dest);
                SchemaRequest.Update update = new SchemaRequest.AddCopyField(source, destList);
                list.add(update);
            }
        }
    }

    private void prepDeleteCopyFields(List<SchemaRequest.Update> list, JSONObject jso) throws JSONException {
        if (jso.has("delete-copy-field")) {
            JSONArray fields = jso.getJSONArray("delete-copy-field");
            for (int i = 0; i < fields.length(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String source = field.getString("source");
                String dest = field.getString("dest");
                List<String> destList = new ArrayList<>();
                destList.add(dest);
                SchemaRequest.Update update = new SchemaRequest.DeleteCopyField(source, destList);
                list.add(update);
            }
        }
    }

    private String applyCmds(String collName, String cmds) {
        String ret = null;
        JSONObject jso = null;
        SolrClient client = SolrClientFactory.getClient();
        try {
            List<SchemaRequest.Update> list = new ArrayList<>();
            jso = new JSONObject(cmds);
            prepAddFields(list, jso);
            prepReplaceFields(list, jso);
            prepDeleteFields(list, jso);
            prepAddCopyFields(list, jso);
            prepDeleteCopyFields(list, jso);
            SchemaRequest.MultiUpdate update = new SchemaRequest.MultiUpdate(list);
            SolrClientFactory.setBasicAuthCredentials(update, ROLES.Admin);
            update.setMethod(METHOD.POST);
            UpdateResponse response = update.process(client, collName);
            List<Object> errors = (List<Object>) response.getResponse().get("errors");
            if (errors != null) {
                Gson gson = new Gson();
                ret = gson.toJson(errors);
            }
        }
        catch (IOException | JSONException | SolrServerException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
        return ret;
    }

    public String saveCollection(String collName, String js, String cmds) {
        String ret = applyCmds(collName, cmds);
        try {
            updateJS(collName, js);
        }
        catch (Exception e) {
            clsStaticData.tra.error(e);
        }
        return ret;
    }

    private void updateJS(String collName, String js) throws Exception {
        File confDir = new File(solrHome + "/" + collName + "/conf");
        File file = new File(confDir, collName + ".js");
        FileUtils.writeStringToFile(file, js, "utf-8");
        String path = "/apps/esci/ui/js/" + collName + ".js";
        ResourceManager.saveToDB(path, js, "esci");
        zkPutFile(collName, collName + ".js", js);
        file = new File(confDir, collName + "-esfct.js");
        String content = FileUtils.readFileToString(file);
        zkPutFile(collName, file.getName(), content);
    }

    private String getFilterQuery(String indexName) {
        Filter filter = new Filter();
        filter.setParams(new HashtableParams());
        String userCode = CurrentESSession.getUserCode();
        String filterText = filter.getFTFilter(userCode, indexName);
        return filterText;
    }

    public String search(String collName, String handler, Map<String, String[]> params) {
        // prepare the parameters
        long startTime = System.currentTimeMillis();
        String ret = null;
        String[] wts = params.get("wt");
        String wt = "json";
        if (wts != null && wts.length > 0) {
            wt = wts[0];
        }
        
        Map<String, String[]> paramsMap;
        
        String[] tr = params.get("trends");
        Trends trends = tr != null && tr.length > 0 && tr[0].equals("true") ? new Trends() : null;
        if (trends != null) {
            paramsMap = trends.prepParams(params);
        } 
        else {
            paramsMap = params;
        }
        
        SolrClient client = SolrClientFactory.getClient();
//        client.setDefaultCollection(collName);
        SolrQuery query = new SolrQuery();
        for (Entry<String, String[]> param : paramsMap.entrySet()) {
            query.add(param.getKey(), param.getValue());
        }

        // add the user / role filter query for the current collection
        String filterQuery = getFilterQuery(collName);
        if (filterQuery.length() > 0) {
            query.add("fq", filterQuery);
        }

        // send the query and get the response
        try {
            query.setRequestHandler("/" + handler);
            QueryRequest request = new QueryRequest(query);
            SolrClientFactory.setBasicAuthCredentials(request, ROLES.ReadOnly);

            if (trends != null) {
                request.setResponseParser(new NoOpResponseParser(wt));
//                client.setParser(new NoOpResponseParser(wt));
                NamedList<Object> rsp = client.request(request, collName);
                ret = trends.process(rsp);
            } else {
                request.setResponseParser(new NoOpResponseParser(wt));
//                client.setParser(new NoOpResponseParser(wt));
                NamedList<Object> rsp = client.request(request, collName);
                ret = (String) rsp.get("response");
            }
        }
        catch (SolrServerException | IOException e) {
            clsStaticData.tra.error(e);
        }
        finally {
            closeClient(client);
        }
        long endTime = System.currentTimeMillis();

        // log the search action in BAM / BIS
        if (handler.equals("select") || handler.equals("clustering") || handler.equals("export")) {
            try {
                String[] qs = params.get("q");
                if (qs != null && qs.length > 0) {
                    bamTools.logActionSrv(BamActionsSIS.SEARCH,
                                          serviceList.STR_SIS,
                                          collName,
                                          "q=" + qs[0],
                                          null,
                                          handler,
                                          null,
                                          null,
                                          endTime - startTime,
                                          null,
                                          null);
                }
            }
            catch (Exception e) {
                clsStaticData.tra.error(e);
            }
        }

        return ret;
    }

    public String getConfigs() {
        String resp = null;
        try {
            List<String> names = new ArrayList<>();
            String confPath = clsStaticData.getServerPath("apps/esci/conf/solr");
            File dir = new File(confPath);
            File[] files = dir.listFiles();
            for (File file : files) {
                if (!file.getName().equalsIgnoreCase("CVS")) {
                    names.add(file.getName());
                }
            }
            HashMap<String, List<String>> map = new HashMap<>();
            map.put("models", names);
            Gson gson = new Gson();
            resp = gson.toJson(map);
        }
        catch (IOException e) {
            clsStaticData.tra.error(e);
        }
        return resp;
    }

}
