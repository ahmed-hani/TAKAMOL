
' Script to exchange data from/to a Word document and a client database
'
'   Getword function : get from doc -> put to database
'
'   PutWord function : get from database -> put to doc
'
'   Author : AHR
'
'   Test line : http://jmf:8080/eversuite/WinExch?Script=scripts/eswin/GetPutWord.vbs&Func=GetWord&Args="E:\Java\modules\eversuite\scripts\eswin\test.doc","","venus","dportal_test","ged-test3","mif","testMFO","MFO","no","",""
'   Test line : http://jmf:8080/eversuite/WinExch?Script=scripts/eswin/GetPutWord.vbs&Func=PutWord&Args="E:\Java\modules\eversuite\scripts\eswin\test.doc","","venus","dportal_test","ged-test3","mif","testMFO","MFO","no","code","2"
'

'======================================================================================
'======================================================================================
'======================================================================================
'======================================================================================

Function GetWord( vIf, vId, vSs, vSd, vUs, vUd, vUt, vPr, vVb, vPn, vPk )
    ResultLog = ""

    ' Open Document
    set Wd = createobject("word.application")
    if lcase(vVb)="yes" then
        Wd.Visible=true
    end if

    ' Various declarations
    Set Fs = CreateObject("Scripting.FileSystemObject") 	' Tester l'existence du fichier en entree
    vSaveChanges=0											' Contourner le prompt de sauvegarde word

    ' 1: Document does not exist
    ' 2: Project does not exist or no echange lines in project

    ' Create and open connections and recordsets
    set Cs = CreateObject("ADODB.Connection")			' System SQL Server Connection
    set Cu = CreateObject("ADODB.Connection")			' User SQL Server Connection
    set Rs = CreateObject("ADODB.Recordset")			' System SQL Recordset
    set Ru = CreateObject("ADODB.Recordset")			' User SQL Recordset
    Cs.Open "Provider=SQLOLEDB.1;Integrated Security=SSPI;Persist Security Info=False;Initial Catalog=" & vSd & ";Data Source=" & vSs
    Cu.Open "Provider=SQLOLEDB.1;Integrated Security=SSPI;Persist Security Info=False;Initial Catalog=" & vUd & ";Data Source=" & vUs

    ' Get Document full path
    ' Compter a partir de la fin jusqu'au premier point
    if vIf="escs" then
        Rs.Open "select CONTENT from CSPARAMS where PARAMSEQ='DocJAIPrefix'", Cs
        vDocPrefix = Rs(0)
        Rs.Close
        Rs.Open "select * from CSDOCS where DKEY=" & vId, Cs
        vLen = Len(Rs("DOCNAME"))
        vextlen = Len(fctSubStr(Rs("DOCNAME"),-1,".")) + 1
        vDoc = Left(Rs("DOCNAME"), vLen - vextlen) & "_" & Rs("VERSION_MAJ") & "." & Rs("VERSION_MIN") & "." & Rs("VERSION_MDF") & Right(Rs("DOCNAME"), vextlen)
        vDoc = vDocPrefix & Rs("DOCPATH") & "/" & vDoc
        Rs.Close
    else
        vDoc=vIf
    end if

    ' Check if the document exists
    vContinue = Fs.FileExists (vDoc)
    if not vContinue then
        ResultLog = ResultLog & chr(10) & "The " & vDoc & " file does not exist" ' To be replaced by a log entry (?)
        sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges
        GetWord = "GetWord - exit function code 1" & ResultLog
        exit function
    end if

    ' Check if there is at least one line in the project
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any instruction lines" ' To be replaced by a log entry (?)
        Rs.Close
        sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges
        GetWord = "GetWord - exit function code 2" & ResultLog
        exit function
    end if
    Rs.Close


    Wd.Documents.Open vDoc

    ' Open target recordset and prepare for writing
    Ru.CursorLocation = 2
    Ru.LockType = 3
    if vPk="" then
        vSql = "SELECT * From " + vUt
        Ru.open vSql, Cu, 1
        Ru.AddNew
    else
        vSql="SELECT * From " + vUt + " where " & vPn & " = " & vPk
        Ru.open vSql, Cu, 1
    end if
    vWr=0


    ' Manage Document Fields
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Field'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Field instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")			' Champ de la base de donnees
            vDocFld=Rs("OIFSFLD")			' Champ du document Word
            for each vFld in Wd.ActiveDocument.fields
                if instr(lcase(vFld.Code), lcase(vDocFld))>0 then
                    Ru(vDbFld)=vFld.Result
                    vWr=1
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Manage Document Properties
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Property'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Property instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")
            vDocFld=Rs("OIFSFLD")
            for each vFld in Wd.ActiveDocument.BuiltInDocumentProperties
                if lcase(vFld.Name) = lcase(vDocFld) then
                    Ru(vDbFld)=vFld.Value
                    vWr=1
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Manage Document Styles
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Style'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Style instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")
            vDocFld=Rs("OIFSFLD")
            for each vFld in Wd.ActiveDocument.Paragraphs
                if lcase(vFld.Style) = lcase(vDocFld) then
                    Ru(vDbFld)=left(vFld.Range.Text,len(vFld.Range.Text)-1) ' Do not take the <RC> at the end of the paragraph
                    vWr=1
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Save new line and close target recordset
    if vWr=1 then
        Ru.Update
    else
        Ru.CancelUpdate
    end if
    Ru.Close
    sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges

    GetWord = "GetWord - exit function code 0" & ResultLog
end function

'======================================================================================
'======================================================================================
'======================================================================================
'======================================================================================

Function PutWord( vIf, vId, vSs, vSd, vUs, vUd, vUt, vPr, vVb, vPn, vPk )
    ResultLog = ""

    ' Open Document
    set Wd = createobject("word.application")
    if lcase(vVb)="yes" then
        Wd.Visible=true
    end if

    ' Various declarations
    Set Fs = CreateObject("Scripting.FileSystemObject")
    vSaveChanges=-1

    ' 1: Document does not exist
    ' 2: Project does not exist or no echange lines in project

    ' Create and open connections and recordsets
    set Cs = CreateObject("ADODB.Connection")			' System SQL Server Connection
    set Cu = CreateObject("ADODB.Connection")			' User SQL Server Connection
    set Rs = CreateObject("ADODB.Recordset")			' System SQL Recordset
    set Ru = CreateObject("ADODB.Recordset")			' User SQL Recordset
    Cs.Open "Provider=SQLOLEDB.1;Integrated Security=SSPI;Persist Security Info=False;Initial Catalog=" & vSd & ";Data Source=" & vSs
    Cu.Open "Provider=SQLOLEDB.1;Integrated Security=SSPI;Persist Security Info=False;Initial Catalog=" & vUd & ";Data Source=" & vUs

    ' Get Document full path
    if vIf="escs" then
        Rs.Open "select CONTENT from CSPARAMS where PARAMSEQ='DocJAIPrefix'", Cs
        vDocPrefix = Rs(0)
        Rs.Close
        Rs.Open "select * from CSDOCS where DKEY=" & vId, Cs
        vLen = Len(Rs("DOCNAME"))
        vextlen = Len(fctSubStr(Rs("DOCNAME"),-1,".")) + 1
        vDoc = Left(Rs("DOCNAME"), vLen - vextlen) & "_" & Rs("VERSION_MAJ") & "." & Rs("VERSION_MIN") & "." & Rs("VERSION_MDF") & Right(Rs("DOCNAME"), vextlen)
        vDoc = vDocPrefix & Rs("DOCPATH") & "/" & vDoc
        Rs.Close
    else
        vDoc=vIf
    end if

    ' Check if the document exists
    vContinue = Fs.FileExists (vDoc)
    if not vContinue then
        ResultLog = ResultLog & chr(10) & "The " & vDoc & " file does not exist" ' To be replaced by a log entry (?)
        sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges
        PutWord = "PutWord - exit function code 1" & ResultLog
        exit function
    end if

    ' Check if there is at least one line in the project
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any instruction lines" ' To be replaced by a log entry (?)
        Rs.Close
        sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges
        PutWord = "PutWord - exit function code 2" & ResultLog
        exit function
    end if
    Rs.Close


    Wd.Documents.Open vDoc

    ' Open target recordset
    vSql="SELECT * From " + vUt + " where " & vPn & " = " & vPk
    Ru.open vSql, Cu

    ' Manage Document Fields
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Field'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Field instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")
            vDocFld=Rs("OIFSFLD")
            for each vFld in Wd.ActiveDocument.fields
                if instr(lcase(vFld.Code), lcase(vDocFld))>0 then
                    vFld.Result=Ru(vDbFld)
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Manage Document Properties
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Property'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Property instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")
            vDocFld=Rs("OIFSFLD")
            for each vFld in Wd.ActiveDocument.BuiltInDocumentProperties
                if lcase(vFld.Name) = lcase(vDocFld) then
                    vFld.Value=Ru(vDbFld)
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Manage Document Styles
    vSql="select * from CSOAEXCH where OIPRNAME='" & vPr & "' and OIFSSTYLE='Style'"
    Rs.Open vSql, Cs, 1
    if Rs.RecordCount<1 then
        ResultLog = ResultLog & chr(10) & "The " & vPr & " project does not include any Style instruction lines" ' To be replaced by a log entry (?)
    else
        while not Rs.EOF
            vDbFld=Rs("OIDBFLD")
            vDocFld=Rs("OIFSFLD")
            for each vFld in Wd.ActiveDocument.Paragraphs
                if lcase(vFld.Style) = lcase(vDocFld) then
                    If (vFld.Range.End - vFld.Range.Start > 1) Then 'If range contains more than linefeed
                        vFld.Range.Collapse
                        vFld.Range.Select
                        Wd.Selection.MoveLeft 1, 1, 1 'wdCharacter=1, wdExtend=1
                        text = Ru(vDbFld)
                        Wd.Selection.TypeText text
                    End If
                    exit for
                end if
            Next
            Rs.MoveNext
        Wend
    end if
    Rs.Close

    ' Save new line and close target recordset
    Ru.Close
    sCloseAll Cs, Cu, Fs, Rs, Wd, vSaveChanges

    PutWord = "PutWord - exit function code 0" & ResultLog
end function

'======================================================================================
'======================================================================================
'======================================================================================
'======================================================================================

Sub sCloseAll( Cs, Cu, Fs, Rs, Wd, vSaveChanges )
	' Close all open object and do not save Word Document
	Cs.Close
	Cu.Close
	Wd.Quit vSaveChanges

	' Deallocate all open objects
	Set Cs=Nothing
	Set Cu=Nothing
	Set Fs=Nothing
	set Rs=Nothing
	Set Wd=Nothing
end sub

Function fctSubStr(vStr, vPos, vSep)
    ' Test : MsgBox fctSubStr("C:\Docs\ahr\000\00000004\CCITT2_1.0.0.tif",-1,".")

    If InStr(vStr,vSep)=0 Then
        fctSubStr=""
    Else
        vVal=Split(vStr,vSep)
        If vPos > UBound(vVal) Then
            fctSubStr=""
        else
            Select Case vPos
                case -1
                    fctSubStr=vVal(UBound(vVal))
                case else
                    fctSubStr=vVal(vPos)
            End Select
        End If
    End if
End Function

