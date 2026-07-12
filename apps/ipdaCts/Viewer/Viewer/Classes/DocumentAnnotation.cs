using ES.CTS.BLL.Case.Logging;
using ESNET.CLS.CORE.DB;
using System;
using System.Data;

namespace MoFA.Upgrade.MOFAViewer.Classes
{
    public class DocumentAnnotation
    {
        #region Properties

        public int ANN_ID { get; set; }

        public string ANN_DocID { get; set; }

        public string ANN_DocPhysicalID { get; set; }

        public byte[] ANN_Data { get; set; }

        public byte[] ANN_Signatures { get; set; }

        #endregion

        #region Methods

        public bool InsertOrUpdate()
        {
            try
            {
                this.ANN_ID = Convert.ToInt32(DbUtil.ExecuteScalar(DbUtil.OpenDataSourceConnection("Appdb"), "usp_CTS_DOCUMENT_ANNOTATIONSInsert_Up", CommandType.StoredProcedure, this.ANN_DocID, this.ANN_DocPhysicalID, this.ANN_Data, this.ANN_Signatures));
                return true;
            }
            catch (Exception ex)
            {
                ESLog.LogEventCTS("SPViewer--DocumentAnnotation--InsertOrUpdate--" + ex.Message);
                return false;
            }
        }

        public string FindByDocId(int docId)
        {
            string dataString = string.Empty;
            try
            {
                dataString = Convert.ToString(DbUtil.ExecuteScalar(DbUtil.OpenDataSourceConnection("appdb"), "usp_CTS_DOCUMENT_ANNOTATIONSSelect", CommandType.StoredProcedure, docId));
                return dataString;
            }
            catch (Exception ex)
            {
                ESLog.LogEventCTS("SPViewer--DocumentAnnotation--FindByDocId--" + ex.Message);
                return dataString;
            }
        }

        public string FindByDocPhysicalId(int docPhysicalId)
        {
            string dataString = string.Empty;
            try
            {
                dataString = Convert.ToString(DbUtil.ExecuteScalar(DbUtil.OpenDataSourceConnection("appdb"), "usp_CTS_DOCUMENT_ANNOTATIONSSelectPhysical", CommandType.StoredProcedure, docPhysicalId));
                return dataString;
            }
            catch (Exception ex)
            {
                ESLog.LogEventCTS("SPViewer--DocumentAnnotation--FindByDocId--" + ex.Message);
                return dataString;
            }
        }

        public string FindSignatureByDocPhysicalId(int docId)
        {
            string dataString = string.Empty;
            try
            {
                dataString = Convert.ToString(DbUtil.ExecuteScalar(DbUtil.OpenDataSourceConnection("appdb"), "usp_CTS_DOCUMENT_ANNOTATIONSSelectSignatures_Up", CommandType.StoredProcedure, docId));
                return dataString;
            }
            catch (Exception ex)
            {
                ESLog.LogEventCTS("SPViewer--DocumentAnnotation--FindSignatureByDocId--" + ex.Message);
                return dataString;
            }
        }

        #endregion
    }
}