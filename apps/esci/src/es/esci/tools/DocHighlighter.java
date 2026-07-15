package es.esci.tools;

import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.request.QueryRequest;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrDocumentList;
import org.apache.solr.common.util.NamedList;
import org.apache.solr.common.util.SimpleOrderedMap;
import org.json.JSONObject;

import com.sun.org.apache.bcel.internal.generic.NEW;

import es.cls.core.clsStaticData;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.sis.FTIndex;
import es.esci.tools.SolrClientFactory.ROLES;
import es.nlp.NlpService;
import es.nlp.sentTokenizer.SentTokenizer;
import es.nlp.sentTokenizer.SentTokenizerFactory;
import es.nlp.sentTokenizer.Sentence;

public class DocHighlighter {

    public String highlight(String coreName, String csuid, String query, String addfields, String hlfields, String lang, boolean sentTokenize) {
        String ret = "";
        try {
            SolrQuery solrQuery = new SolrQuery();
            solrQuery.setQuery(FTIndex.CS_UID + ":" + csuid);
            solrQuery.add("hl.q", query);
            solrQuery.setFields(addfields);
            solrQuery.addHighlightField(hlfields);
            solrQuery.setHighlightFragsize(0);
            solrQuery.setIncludeScore(false);
            solrQuery.setHighlightRequireFieldMatch(false);

            QueryRequest request = new QueryRequest(solrQuery);
            SolrClientFactory.setBasicAuthCredentials(request, ROLES.ReadOnly);
            SolrClient client = SolrClientFactory.getClient();

            NamedList<?> nl = client.request(request, coreName);
            SolrDocumentList docs = (SolrDocumentList) nl.get("response");
            SimpleOrderedMap<?> hl = (SimpleOrderedMap<?>) nl.get("highlighting");

            if (docs.size() == 1) {
                SolrDocument doc = docs.get(0);
                Map<String, Collection<Object>> dfmap = doc.getFieldValuesMap();
//                System.out.println(dfmap.toString());
//                String df  = dfmap.toString();
                JSONObject jso = new JSONObject();
                jso.put("flds", dfmap);
                

                SimpleOrderedMap<?> som = (SimpleOrderedMap<?>) hl.get(csuid);
                Map<String, String> hlmap = formHilights((String) doc.getFirstValue(lang), som, sentTokenize);
                jso.put("hlds", hlmap);
                ret = jso.toString();
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        return ret;
    }

    private Map<String, String> formHilights(String lang, SimpleOrderedMap<?> som, boolean sentTokenize) {
        SentTokenizer sentTok = null;
        if (sentTokenize) {
            if (lang == null || lang.equals(""))
                lang = "XX";
            SentTokenizerFactory stfact = ((NlpService) clsStaticData._serviceManager.getService(serviceList.STR_NLP)).getSentTokenizerFact();
            sentTok = stfact.getExtractor(lang);
        }

        Map<String, String> m = new HashMap<String, String>();
        for (Entry<String, ?> entry : som) {
            String brSentences = "";

            List<String> texts = (List<String>) entry.getValue();
            for (String text : texts) {
                if (sentTokenize && sentTok != null) {
                    for (Sentence sent : sentTok.extract(lang, text))
                        brSentences += sent.getText() + "<br>";
                }
                else
                    brSentences += text + "<br>";
            }
            m.put(entry.getKey(), brSentences);
        }
        return m;
    }

}
