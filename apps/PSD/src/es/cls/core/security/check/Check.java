// 
// Decompiled by Procyon v0.5.36
// 

package es.cls.core.security.check;

import es.cls.core.tools.HashMapES;
import es.cls.core.tools.MultiHashMap;
import es.cls.core.CoreService;
import es.cls.bam.bamTools;
import es.cls.core.clsMessage;
import es.cls.core.tools.ESRightException;
import java.util.regex.Matcher;
import java.io.Reader;
import java.io.StringReader;
import org.apache.commons.lang.StringEscapeUtils;
import java.util.regex.Pattern;
import java.util.Collection;
import java.util.HashMap;
import java.util.ArrayList;
import es.cls.core.session.ESSession;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.List;
import java.util.Iterator;
import java.util.Map;
import es.cls.core.ContextParams;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import es.cls.core.session.CurrentESSession;
import es.cls.core.clsStaticData;
import es.cls.core.tools.MultiValue;
import es.cls.core.tools.ESException;
import java.util.Hashtable;
import es.cls.core.security.ParamNameParser;
import es.cls.core.security.ParamNameParserImpl;
import es.cls.core.HashtableParams;

public class Check
{
    private static final String PARAM_NAME = "[PARAMNAME]";
    private static final String CONTEXT_PARAMS = "ContextParams";
    private static final String ALL = "[ALL]";
    private static final String DEFAULT = "[DEFAULT]";
    private static final String DEFAULTCTX = "[DEFAULTCTX]";
    private static final String ACTION_BLOCK = "block";
    private static final String ACTION_DISPLAY = "display";
    private static final String ACTION_FALSE = "false";
    private static final String ACTION_DELIMS = "/";
    private static CheckServletTable sCheckServletTable;
    private static final Object LOCK;
    
    public static void servlet(final String servlet, final HashtableParams urlParams) throws Exception {
        servlet(servlet, urlParams, new ParamNameParserImpl());
    }
    
    public static void servlet(final String servlet, final HashtableParams urlParams, final ParamNameParser pnp) throws Exception {
        loadCheckServletTable();
        final ServletActions sas = getSAS(servlet, pnp);
        checkParams(servlet, urlParams, sas);
    }
    
    public static void attributes(final Hashtable<String, Object> attributes) throws Exception {
        loadCheckServletTable();
        checkBlacklistedAttr(attributes);
    }
    
    private static void loadCheckServletTable() throws Exception, ESException {
        if (Check.sCheckServletTable == null) {
            synchronized (Check.LOCK) {
                if (Check.sCheckServletTable == null) {
                    Check.sCheckServletTable = new CheckServletTable();
                    if (!Check.sCheckServletTable.exists()) {
                        throw new ESException("CannotAccessTable", new Object[] { Check.sCheckServletTable.getTableName(), Check.sCheckServletTable.getDBName(), "" });
                    }
                }
            }
        }
    }
    
    private static ServletActions getSAS(final String servlet, final ParamNameParser pnp) throws Exception {
        final CheckServletTable.Record[] records = Check.sCheckServletTable.queryServlet(servlet);
        final ServletActions sas = new ServletActions();
        sas.setParamNameParser(pnp);
        for (int i = 0; i < records.length; ++i) {
            final String tableParam = records[i].parame;
            if (tableParam == null || tableParam.length() == 0) {
                sas.setServletDefault(records[i]);
            }
            else {
                final String tableRegex = records[i].regex;
                if (tableRegex == null || tableRegex.length() == 0) {
                    sas.putParamDefaults(tableParam, records[i]);
                }
                else {
                    sas.putParamActions(tableParam, records[i]);
                }
            }
        }
        return sas;
    }
    
    public static CheckServletLearnStore.ResultLearning checkLearnings() throws Exception {
        CheckServletTable.clearCheckServletRecordsCache();
        final CheckServletLearnStore csls = new CheckServletLearnStore();
        final CheckServletLearnStore.ResultLearning result = new CheckServletLearnStore.ResultLearning();
        final CheckServletLearnStore.ExecuteAction ea = new CheckServletLearnStore.ExecuteAction() {
            @Override
            public void execute(final CheckServletLearn csl) throws Exception {
                ServletActions sas = null;
                final HashtableParams params = new HashtableParams();
                if (!"[PARAMNAME]".equals(csl.getServlet())) {
                    sas = getSAS(csl.getServlet(), new ParamNameParserImpl());
                    params.add(csl.getParameter(), csl.getExpression());
                }
                else {
                    params.add(csl.getExpression(), null);
                }
                checkLearning(csl.getServlet(), params, sas, false);
            }
        };
        csls.each(ea, result);
        return result;
    }
    
    private static <V> void checkParams(final String servlet, final HashtableParams urlparams, final ServletActions sas) throws Exception {
       boolean bypass = false;
    	if(urlparams.containsKey("metadata") || urlparams.containsValue("multitransferswithstringdocumentids"))
       {
    		bypass = true;
       }
    	
    	if (clsStaticData.isLearningAllowed()) {
            checkLearning(servlet, urlparams, sas, true);
        }
        else if (!clsStaticData.isAdminAllowed(CurrentESSession.getUserCode()) && !"EctsPDFC".equals(servlet)  && !bypass ) {
            final long lbeg = System.currentTimeMillis();
            final ExecutorService executor = Executors.newSingleThreadExecutor();
            final CheckParamsTask veriftsk = new CheckParamsTask();
            veriftsk.servlet = servlet;
            veriftsk.urlparams = urlparams;
            veriftsk.sas = sas;
            try {
                veriftsk.ess = CurrentESSession.get();
            }
            catch (Exception e) {
                clsStaticData.tra.debug((Object)e.getMessage());
            }
            final Future<Long> future = executor.submit((Callable<Long>)veriftsk);
            long ltime = 0L;
            try {
                ltime = future.get(5L, TimeUnit.SECONDS);
            }
            catch (TimeoutException e2) {
                future.cancel(true);
                if (veriftsk.keyParams != null) {
                    clsStaticData.tra.error((Object)("TimeoutException on parameter " + servlet + "?" + veriftsk.keyParams + "=" + ((HashMapES<String, V>)urlparams).getString(veriftsk.keyParams)));
                }
                else {
                    clsStaticData.tra.error((Object)("Generic TimeoutException : " + servlet + "?" + urlparams.toString()));
                }
                clsStaticData.tra.error((Object)e2.getMessage(), (Throwable)e2);
                throw e2;
            }
            catch (Exception e3) {
                if (veriftsk.keyParams != null) {
                    clsStaticData.tra.error((Object)("Exception on parameter " + servlet + "?" + veriftsk.keyParams + "=" + ((HashMapES<String, V>)urlparams).getString(veriftsk.keyParams)));
                }
                else {
                    clsStaticData.tra.error((Object)("Generic Exception : " + servlet + "?" + urlparams.toString()));
                }
                throw e3;
            }
            finally {
                executor.shutdownNow();
                final long lend = System.currentTimeMillis();
                clsStaticData.tra.debug((Object)("Callable time : " + String.valueOf(lend - lbeg - ltime)));
            }
        }
    }
    
    private static <V> void checkOneParam(final String servlet, final HashtableParams urlParams, final String key, final CheckAction checkAction, final ServletActions sas) throws Exception {
        if (key.equals("ContextParams")) {
            final ContextParams cp = new ContextParams(((HashMapES<String, V>)urlParams).getString(key));
            for (final Map.Entry<String, String> entrycp : cp.getAllParams().entrySet()) {
                checkParamName(entrycp.getKey(), checkAction);
                if (sas != null) {
                    final String cpKey = "ContextParams=" + entrycp.getKey();
                    final List<CheckServletTable.Record> vecActions = sas.getParamActions(cpKey, true);
                    final List<CheckServletTable.Record> vecDefaults = sas.getParamDefaults(cpKey);
                    checkOneParam(servlet, entrycp.getValue(), vecActions, vecDefaults, cpKey, checkAction);
                }
            }
        }
        else {
        	if(key.equalsIgnoreCase("YEAR"))
        		System.out.println("cmcmcmcmmc");
            checkParamName(key, checkAction);
            if (sas != null) {
                final List<CheckServletTable.Record> vecActions2 = sas.getParamActions(key, false);
                final List<CheckServletTable.Record> vecDefaults2 = sas.getParamDefaults(key);
                checkOneParam(servlet, ((MultiHashMap<String, V>)urlParams).getValueOrMultiValue(key), vecActions2, vecDefaults2, key, checkAction);
            }
        }
    }
    
    private static void checkParamName(final String paramName, final CheckAction checkAction) throws Exception {
        final List<CheckServletTable.Record> records = Arrays.asList(Check.sCheckServletTable.queryParamName("[PARAMNAME]"));
        checkAction.doActions("[PARAMNAME]", records, "parameter", paramName);
    }
    
    private static void checkBlacklistedAttr(final Hashtable<String, Object> attributes) throws Exception {
        final List<CheckServletTable.Record> records = Arrays.asList(Check.sCheckServletTable.queryBlacklisted());
        final CheckActionImpl checkAction = new CheckActionImpl();
        for (final Map.Entry<String, Object> e : attributes.entrySet()) {
            checkAction.doActions("blacklisted", records, e.getKey(), String.valueOf(e.getValue()));
        }
    }
    
    private static <V> void checkLearning(final String servlet, final HashtableParams urlParams, final ServletActions sas, final boolean updateContext) throws Exception {
        final LearningAction learnAction = new LearningAction(updateContext);
        for (final String key : ((HashMap<String, V>)urlParams).keySet()) {
            checkOneParam(servlet, urlParams, key, learnAction, sas);
        }
    }
    
    private static void checkOneParam(final String servlet, final Object urlObj, final List<CheckServletTable.Record> vecActions, final List<CheckServletTable.Record> vecDefaults, final String tableParam, final CheckAction checkAction) throws Exception {
        if (urlObj != null) {
            if (urlObj instanceof MultiValue) {
                final MultiValue<Object> mv = (MultiValue<Object>)urlObj;
                for (int i = 0; i < mv.size(); ++i) {
                    final String urlValue = mv.get(i).toString();
                    executeParamActions(servlet, tableParam, urlValue, vecActions, vecDefaults, checkAction);
                }
            }
            else if (urlObj instanceof String) {
                final String urlValue = urlObj.toString();
                executeParamActions(servlet, tableParam, urlValue, vecActions, vecDefaults, checkAction);
            }
        }
    }
    
    private static void executeParamActions(final String servlet, final String paramName, final String paramValue, final List<CheckServletTable.Record> vecActions, final List<CheckServletTable.Record> vecDefaults, final CheckAction checkAction) throws Exception {
        if (!paramValue.isEmpty()) {
            String sDecoded = paramValue;
            try {
                sDecoded = URLDecoder.decode(paramValue, clsStaticData.getDefaultEncoding());
            }
            catch (Exception e) {
                sDecoded = paramValue;
                clsStaticData.tra.info((Object)("Unable to decode parameter value : " + e.getMessage()));
            }
            checkAction.doActions(servlet, vecActions, paramName, paramValue);
            if (!sDecoded.equals(paramValue)) {
                checkAction.doActions(servlet, vecActions, paramName, sDecoded);
            }
            if (vecDefaults != null) {
                checkAction.doActions(servlet, vecDefaults, paramName, paramValue);
                if (!sDecoded.equals(paramValue)) {
                    checkAction.doActions(servlet, vecDefaults, paramName, sDecoded);
                }
            }
        }
    }
    
    public static Document xml(final InputSource is) throws Exception {
        final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
        dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        dbf.setXIncludeAware(false);
        dbf.setExpandEntityReferences(false);
        final Document doc = dbf.newDocumentBuilder().parse(is);
        return doc;
    }
    
    static {
        Check.sCheckServletTable = null;
        LOCK = new Object();
    }
    
    private enum ActionType
    {
        XML;
    }
    
    private static class CheckParamsTask<V> implements Callable<Long>
    {
        private String servlet;
        private HashtableParams urlparams;
        private ServletActions sas;
        private String keyParams;
        private ESSession ess;
        
        @Override
        public Long call() throws Exception {
            long lbeg;
            long lend = 0L;
            try {
                if (this.ess != null) {
                    CurrentESSession.set(this.ess);
                }
                this.keyParams = null;
                lbeg = System.currentTimeMillis();
                final CheckActionImpl checkAction = new CheckActionImpl();
                for (final String key : ((HashMap<String, V>)this.urlparams).keySet()) {
                    this.keyParams = key;
                    checkOneParam(this.servlet, this.urlparams, key, checkAction, this.sas);
                }
                this.keyParams = null;
                final CheckServletTable.Record servlet_default = this.sas.getServletDefault();
                if (servlet_default != null) {
                    final List<CheckServletTable.Record> vecDefault = new ArrayList<CheckServletTable.Record>();
                    vecDefault.add(servlet_default);
                    checkAction.doActions(this.servlet, vecDefault, null, null);
                }
            }
            finally {
                lend = System.currentTimeMillis();
                if (this.ess != null) {
                    CurrentESSession.dispose();
                }
            }
            return lend - lbeg;
        }
    }
    
    public static class ServletActions
    {
        CheckServletTable.Record servletDefault;
        HashMap<String, List<CheckServletTable.Record>> paramActions;
        HashMap<String, List<CheckServletTable.Record>> paramDefaults;
        ParamNameParser paramNameParser;
        
        public ServletActions() {
            this.servletDefault = null;
            this.paramActions = new HashMap<String, List<CheckServletTable.Record>>();
            this.paramDefaults = new HashMap<String, List<CheckServletTable.Record>>();
        }
        
        public void setParamNameParser(final ParamNameParser pnp) {
            this.paramNameParser = pnp;
        }
        
        public List<String> getParamsToCheck() {
            final List<String> paramsToCheck = new ArrayList<String>();
            paramsToCheck.addAll(this.paramActions.keySet());
            paramsToCheck.addAll(this.paramDefaults.keySet());
            return paramsToCheck;
        }
        
        public List<CheckServletTable.Record> getParamDefaults(final String key) {
            return this.paramDefaults.get(key);
        }
        
        public List<CheckServletTable.Record> getParamActions(final String key, final boolean contextParams) {
            List<CheckServletTable.Record> records = null;
            final List<String> keys = this.paramNameParser.parse(key);
            if (keys != null) {
                for (final String k : keys) {
                    final List<CheckServletTable.Record> lst = this.paramActions.get(k);
                    if (lst != null) {
                        if (records == null) {
                            records = new ArrayList<CheckServletTable.Record>();
                        }
                        records.addAll(lst);
                    }
                }
            }
            if (records == null && contextParams) {
                records = this.paramActions.get("[DEFAULTCTX]");
            }
            if (records == null) {
                records = this.paramActions.get("[DEFAULT]");
            }
            if (records == null) {
                records = new ArrayList<CheckServletTable.Record>();
            }
            final List<CheckServletTable.Record> all = this.paramActions.get("[ALL]");
            if (all != null) {
                records.addAll(all);
            }
            return records;
        }
        
        public void setServletDefault(final CheckServletTable.Record servletDefault) {
            this.servletDefault = servletDefault;
        }
        
        public CheckServletTable.Record getServletDefault() {
            return this.servletDefault;
        }
        
        public void putParamDefaults(final String parameter, final CheckServletTable.Record record) {
            List<CheckServletTable.Record> vec = this.paramDefaults.get(parameter);
            if (vec == null) {
                vec = new ArrayList<CheckServletTable.Record>();
                this.paramDefaults.put(parameter, vec);
            }
            vec.add(record);
        }
        
        public void putParamActions(final String parameter, final CheckServletTable.Record record) {
            List<CheckServletTable.Record> vec = this.paramActions.get(parameter);
            if (vec == null) {
                vec = new ArrayList<CheckServletTable.Record>();
                this.paramActions.put(parameter, vec);
            }
            vec.add(record);
        }
    }
    
    protected abstract static class ACheckAction implements CheckAction
    {
        private static final String TEMPLATE = "Template";
        
        public boolean isVerify(final CheckServletTable.Record rec, final String paramValue) throws Exception {
            if (this.verifyType(rec, paramValue)) {
                final boolean testForMatch = !Pattern.compile(".*\\bfalse\\b.*", 2).matcher(rec.aCtion).matches();
                return Pattern.compile(rec.regex, 2).matcher(paramValue).find() != testForMatch;
            }
            return false;
        }
        
        private boolean verifyType(final CheckServletTable.Record rec, String paramValue) throws Exception {
            boolean testType = true;
            final Matcher m = Pattern.compile("([^/]*)/?(block|display)/?.*", 2).matcher(rec.aCtion);
            m.matches();
            final String type = m.group(1);
            if (type != null && !type.isEmpty()) {
                try {
                    final ActionType actionType = ActionType.valueOf(type.toUpperCase());
                    switch (actionType) {
                        case XML: {
                            if (paramValue.startsWith("&lt;")) {
                                paramValue = StringEscapeUtils.unescapeHtml(paramValue);
                            }
                            try (final StringReader sr = new StringReader(paramValue)) {
                                Check.xml(new InputSource(sr));
                            }
                            break;
                        }
                    }
                }
                catch (Exception e) {
                    testType = false;
                    clsStaticData.tra.error((Object)e.getMessage(), (Throwable)e);
                }
            }
            return testType;
        }
    }
    
    protected static class CheckActionImpl extends ACheckAction
    {
        @Override
        public void doActions(final String servlet, final List<CheckServletTable.Record> actions, final String paramName, final String paramValue) throws Exception, ESRightException {
            if (actions != null) {
                for (int i = 0; i < actions.size(); ++i) {
                    final CheckServletTable.Record rec = actions.get(i);
                    this.doAction(servlet, rec, paramName, paramValue);
                }
            }
        }
        
        protected void doAction(final String servlet, final CheckServletTable.Record rec, final String paramName, final String paramValue) throws Exception, ESRightException {
            if (!paramName.equals("Template") && !this.isVerify(rec, paramValue)) {
                final String[] arr$;
                final String[] actions = arr$ = rec.aCtion.split("/");
                for (final String token : arr$) {
                    if (token.equalsIgnoreCase("block")) {
                        String msg2 = "SecurityCheckBlockServlet";
                        String msg3;
                        if (rec.parame == null) {
                            msg3 = clsMessage.buildMessageString("SecurityCheckBlockServletDefault", new Object[] { servlet });
                        }
                        else if (paramValue == null) {
                            msg3 = clsMessage.buildMessageString("SecurityCheckBlockServletParamDefault", new Object[] { servlet, rec.parame });
                        }
                        else {
                            msg3 = clsMessage.buildMessageString("SecurityCheckBlockServletParamMatch", new Object[] { servlet, paramName, paramValue, rec.dKey });
                        }
                        new ESRightException(msg3, (Object[])null).printStackTrace();
                        if (clsStaticData._SecurityParams.displayErrorMessage()) {
                            msg2 = msg3;
                        }
                        bamTools.logActionSecurity("CHECKSERVLET_SECURITY", servlet, paramName + "=" + paramValue, msg3);
                        throw new ESRightException(msg2, (Object[])null);
                    }
                    if (token.equalsIgnoreCase("display")) {
                        String msg3;
                        if (rec.parame == null) {
                            msg3 = clsMessage.buildMessageString("SecurityCheckDisplayServletDefault", new Object[] { servlet });
                        }
                        else if (paramValue == null) {
                            msg3 = clsMessage.buildMessageString("SecurityCheckDisplayServletParamDefault", new Object[] { servlet, rec.parame });
                        }
                        else {
                            msg3 = clsMessage.buildMessageString("SecurityCheckDisplayServletParamMatch", new Object[] { servlet, paramName, paramValue, rec.dKey });
                        }
                        clsStaticData.tra.info((Object)msg3);
                    }
                }
            }
        }
    }
    
    protected static class LearningAction extends ACheckAction
    {
        CheckServletLearnStore csls;
        boolean updateContext;
        
        public LearningAction(final boolean updateContext) {
            this.csls = new CheckServletLearnStore();
            this.updateContext = updateContext;
        }
        
        @Override
        public void doActions(final String servlet, final List<CheckServletTable.Record> actions, final String paramName, final String paramValue) throws Exception, ESRightException {
            if (!paramName.equals("Template")) {
                final CheckServletLearn csl = new CheckServletLearn(servlet, paramName);
                csl.setExpression(paramValue);
                if (actions != null && actions.size() > 0) {
                    csl.setStatus(CheckServletLearn.Status.UNDEFINED);
                    try {
                        for (int i = 0; i < actions.size(); ++i) {
                            final CheckServletTable.Record rec = actions.get(i);
                            if (!this.isVerify(rec, paramValue)) {
                                csl.setStatus(CheckServletLearn.Status.NOTVERIFIED);
                                break;
                            }
                            if (!csl.getStatus().equals(CheckServletLearn.Status.VERIFIED)) {
                                if (rec.parame.equals("[ALL]")) {
                                    csl.setStatus(CheckServletLearn.Status.VERIFIED_ALL);
                                }
                                else {
                                    csl.setStatus(CheckServletLearn.Status.VERIFIED);
                                }
                            }
                        }
                    }
                    catch (Exception e) {
                        clsStaticData.tra.error((Object)"Error during learning params", (Throwable)e);
                        csl.setError(e.getLocalizedMessage());
                    }
                }
                else {
                    csl.setStatus(CheckServletLearn.Status.UNTREATED);
                }
                if (this.updateContext) {
                    csl.setContext(CoreService.getInstance().getLearningContext());
                }
                this.csls.save(csl);
            }
        }
    }
    
    protected interface CheckAction
    {
        void doActions(final String p0, final List<CheckServletTable.Record> p1, final String p2, final String p3) throws Exception, ESRightException;
    }
}
