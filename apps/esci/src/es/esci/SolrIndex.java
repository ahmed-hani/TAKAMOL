
package es.esci;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.SortField;
import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrQuery.SortClause;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.impl.CloudSolrClient;
import org.apache.solr.client.solrj.impl.HttpSolrClient;
import org.apache.solr.client.solrj.request.QueryRequest;
import org.apache.solr.client.solrj.response.QueryResponse;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.params.MapSolrParams;
import org.apache.solr.common.params.SolrParams;
import org.apache.solr.common.util.NamedList;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.sis.FTIndex;
import es.cls.sis.FTPhysIndex;
import es.cls.sis.index.ExtIndexWriter;
import es.esci.tools.SolrClientFactory;
import es.esci.tools.SolrClientFactory.ROLES;

public class SolrIndex extends FTPhysIndex {

    public static final String SCORE = "score";
    private SolrClient         client;

    public SolrIndex(String name, String path) {
        super(name, path);
        if (path.startsWith("core:")) {
            SolrClient csClient = SolrClientFactory.getClient();
            if (csClient != null) {
                if (csClient instanceof CloudSolrClient)
                    ((CloudSolrClient) csClient).setDefaultCollection(name);
                clsStaticData.tra.debug("SolrClient Create : " + csClient.toString());
                type = FTIndex.IndexType.SolrCloud;
                client = csClient;
            }
        }
        else if (path.startsWith("http")) {
            client = new HttpSolrClient(path);
            type = FTIndex.IndexType.HttpSolr;
        }
    }

    public void delete() {

        if (client != null) {
            try {
                client.deleteByQuery("*:*");
                client.commit();
                client.optimize();
            }
            catch (SolrServerException | IOException e) {
                e.printStackTrace();
            }
        }
    }

    public ExtIndexWriter createWriter(Analyzer analyzer, boolean init) throws IOException, SolrServerException {
        if (indexWriter == null || client != null) {
            indexWriter = new ExtIndexWriter(client, type);
            indexWriter.setIndexName(getName());
        }
        if (init && indexWriter != null) {
            indexWriter.initialize();
        }
        return indexWriter;
    }

    public void setRealPath(String path2) {
    }

    public boolean isNotEmpty() {
        boolean notEmpty = false;
        if (this.realPath != null) {
            try {
                Map<String, String> map = new HashMap<String, String>();
                map.put("q", "*:*");
                SolrParams params = new MapSolrParams(map);
                QueryResponse response = client.query(params);
                notEmpty = (response.getResults().getNumFound() > 0);
            }
            catch (Exception e) {
                clsStaticData.tra.error("can't verify if index is empty or not", e);
                notEmpty = false;
            }
        }
        return notEmpty;
    }

    public boolean initIfNot() {
        return true;
    }

    public IndexSearcher createSearcher() {
        return null;
    }

    public SolrDocumentList search(SortField[] sortFields, String q) {
        SolrDocumentList docs = null;
        SolrQuery sq = new SolrQuery(q);
        sq.setFields(SCORE + ",*");
        sq.setSorts(buildSorts(sortFields));
        // add the user / role filter query for the current collection
        String filterQuery = getFilterQuery(name);
        if (filterQuery.length() > 0)
            sq.add("fq", filterQuery);
        QueryRequest request = new QueryRequest(sq);
        SolrClientFactory.setBasicAuthCredentials(request, ROLES.ReadOnly);
        try {
            NamedList<Object> rsp = client.request(request, name);
            docs = (SolrDocumentList) rsp.get("response");
        }
        catch (SolrServerException | IOException e) {
            e.printStackTrace();
        }
        return docs;
    }

    private String getFilterQuery(String indexName) {
        Filter filter = new Filter();
        filter.setParams(new HashtableParams());
        String userCode = CurrentESSession.getUserCode();
        String filterText = filter.getFTFilter(userCode, indexName);
        return filterText;
    }

    private List<SortClause> buildSorts(SortField[] sortFields) {
        List<SortClause> sorts = new ArrayList<SortClause>(sortFields.length);
        for (int i = 0; i < sortFields.length; i++) {
            SortField sf = sortFields[i];
            sorts.add(new SortClause(sf.getField(), sf.getReverse() ? SolrQuery.ORDER.desc : SolrQuery.ORDER.asc));
        }
        return sorts;
    }

    public void prepareClone(String dataDir, String indexName, String suffix) {
        // deprecated
    }

    // solr 4.1.12
    public void rollIndex(String indexName, String suffix) {
        // deprecated
    }

    @Override
    public List<IndexReader> createReader() {
        ArrayList<IndexReader> l = new ArrayList<IndexReader>();
        IndexSearcher searcher = createSearcher();
        if (searcher != null) {
            IndexReader r = searcher.getIndexReader();
            if (r != null) {
                r.incRef();
                l.add(r);
            }
        }
        return l;
    }

    @Override
    public String getURL() {
        String url = null;
        if (path.startsWith("http")) {
            url = path;
        }
        else {
            String context = clsStaticData.getParamString(clsStaticData.SDPARAM_CORE_CONTEXTURL);
            url = context + "/" + name;
        }
        return url.substring(7);
    }

}
