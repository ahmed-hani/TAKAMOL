
package org.tempuri;

import javax.xml.bind.JAXBElement;
import javax.xml.bind.annotation.XmlElementDecl;
import javax.xml.bind.annotation.XmlRegistry;
import javax.xml.namespace.QName;
import org.datacontract.schemas._2004._07.activedirectory.UserInfo;
import org.datacontract.schemas._2004._07.activedirectory.UserInfoInBoth;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the org.tempuri package. 
 * &lt;p&gt;An ObjectFactory allows you to programatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {

    private final static QName _UserLoginUserName_QNAME = new QName("http://tempuri.org/", "UserName");
    private final static QName _UserLoginPassword_QNAME = new QName("http://tempuri.org/", "Password");
    private final static QName _GetUserInfoResponseGetUserInfoResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoResult");
    private final static QName _GetUserInfoForMOHEResponseGetUserInfoForMOHEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoForMOHEResult");
    private final static QName _GetUserInfoForMOEResponseGetUserInfoForMOEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoForMOEResult");
    private final static QName _GetUserInfoByUserNameResponseGetUserInfoByUserNameResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByUserNameResult");
    private final static QName _GetUserInfoByUserNameForMOHEResponseGetUserInfoByUserNameForMOHEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByUserNameForMOHEResult");
    private final static QName _GetUserInfoByUserNameForMOEResponseGetUserInfoByUserNameForMOEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByUserNameForMOEResult");
    private final static QName _GetUserInfoByEmployeeIDEmployeeID_QNAME = new QName("http://tempuri.org/", "EmployeeID");
    private final static QName _GetUserInfoByEmployeeIDResponseGetUserInfoByEmployeeIDResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByEmployeeIDResult");
    private final static QName _GetUserInfoByEmployeeIDForMOHEResponseGetUserInfoByEmployeeIDForMOHEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByEmployeeIDForMOHEResult");
    private final static QName _GetUserInfoByEmployeeIDForMOEResponseGetUserInfoByEmployeeIDForMOEResult_QNAME = new QName("http://tempuri.org/", "GetUserInfoByEmployeeIDForMOEResult");

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: org.tempuri
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link UserLogin }
     * 
     */
    public UserLogin createUserLogin() {
        return new UserLogin();
    }

    /**
     * Create an instance of {@link UserLoginResponse }
     * 
     */
    public UserLoginResponse createUserLoginResponse() {
        return new UserLoginResponse();
    }

    /**
     * Create an instance of {@link UserLoginForMOHE }
     * 
     */
    public UserLoginForMOHE createUserLoginForMOHE() {
        return new UserLoginForMOHE();
    }

    /**
     * Create an instance of {@link UserLoginForMOHEResponse }
     * 
     */
    public UserLoginForMOHEResponse createUserLoginForMOHEResponse() {
        return new UserLoginForMOHEResponse();
    }

    /**
     * Create an instance of {@link UserLoginForMOE }
     * 
     */
    public UserLoginForMOE createUserLoginForMOE() {
        return new UserLoginForMOE();
    }

    /**
     * Create an instance of {@link UserLoginForMOEResponse }
     * 
     */
    public UserLoginForMOEResponse createUserLoginForMOEResponse() {
        return new UserLoginForMOEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfo }
     * 
     */
    public GetUserInfo createGetUserInfo() {
        return new GetUserInfo();
    }

    /**
     * Create an instance of {@link GetUserInfoResponse }
     * 
     */
    public GetUserInfoResponse createGetUserInfoResponse() {
        return new GetUserInfoResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoForMOHE }
     * 
     */
    public GetUserInfoForMOHE createGetUserInfoForMOHE() {
        return new GetUserInfoForMOHE();
    }

    /**
     * Create an instance of {@link GetUserInfoForMOHEResponse }
     * 
     */
    public GetUserInfoForMOHEResponse createGetUserInfoForMOHEResponse() {
        return new GetUserInfoForMOHEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoForMOE }
     * 
     */
    public GetUserInfoForMOE createGetUserInfoForMOE() {
        return new GetUserInfoForMOE();
    }

    /**
     * Create an instance of {@link GetUserInfoForMOEResponse }
     * 
     */
    public GetUserInfoForMOEResponse createGetUserInfoForMOEResponse() {
        return new GetUserInfoForMOEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserName }
     * 
     */
    public GetUserInfoByUserName createGetUserInfoByUserName() {
        return new GetUserInfoByUserName();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserNameResponse }
     * 
     */
    public GetUserInfoByUserNameResponse createGetUserInfoByUserNameResponse() {
        return new GetUserInfoByUserNameResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserNameForMOHE }
     * 
     */
    public GetUserInfoByUserNameForMOHE createGetUserInfoByUserNameForMOHE() {
        return new GetUserInfoByUserNameForMOHE();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserNameForMOHEResponse }
     * 
     */
    public GetUserInfoByUserNameForMOHEResponse createGetUserInfoByUserNameForMOHEResponse() {
        return new GetUserInfoByUserNameForMOHEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserNameForMOE }
     * 
     */
    public GetUserInfoByUserNameForMOE createGetUserInfoByUserNameForMOE() {
        return new GetUserInfoByUserNameForMOE();
    }

    /**
     * Create an instance of {@link GetUserInfoByUserNameForMOEResponse }
     * 
     */
    public GetUserInfoByUserNameForMOEResponse createGetUserInfoByUserNameForMOEResponse() {
        return new GetUserInfoByUserNameForMOEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeID }
     * 
     */
    public GetUserInfoByEmployeeID createGetUserInfoByEmployeeID() {
        return new GetUserInfoByEmployeeID();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeIDResponse }
     * 
     */
    public GetUserInfoByEmployeeIDResponse createGetUserInfoByEmployeeIDResponse() {
        return new GetUserInfoByEmployeeIDResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeIDForMOHE }
     * 
     */
    public GetUserInfoByEmployeeIDForMOHE createGetUserInfoByEmployeeIDForMOHE() {
        return new GetUserInfoByEmployeeIDForMOHE();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeIDForMOHEResponse }
     * 
     */
    public GetUserInfoByEmployeeIDForMOHEResponse createGetUserInfoByEmployeeIDForMOHEResponse() {
        return new GetUserInfoByEmployeeIDForMOHEResponse();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeIDForMOE }
     * 
     */
    public GetUserInfoByEmployeeIDForMOE createGetUserInfoByEmployeeIDForMOE() {
        return new GetUserInfoByEmployeeIDForMOE();
    }

    /**
     * Create an instance of {@link GetUserInfoByEmployeeIDForMOEResponse }
     * 
     */
    public GetUserInfoByEmployeeIDForMOEResponse createGetUserInfoByEmployeeIDForMOEResponse() {
        return new GetUserInfoByEmployeeIDForMOEResponse();
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = UserLogin.class)
    public JAXBElement<String> createUserLoginUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, UserLogin.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = UserLogin.class)
    public JAXBElement<String> createUserLoginPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, UserLogin.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = UserLoginForMOHE.class)
    public JAXBElement<String> createUserLoginForMOHEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, UserLoginForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = UserLoginForMOHE.class)
    public JAXBElement<String> createUserLoginForMOHEPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, UserLoginForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = UserLoginForMOE.class)
    public JAXBElement<String> createUserLoginForMOEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, UserLoginForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = UserLoginForMOE.class)
    public JAXBElement<String> createUserLoginForMOEPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, UserLoginForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfo.class)
    public JAXBElement<String> createGetUserInfoUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfo.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = GetUserInfo.class)
    public JAXBElement<String> createGetUserInfoPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, GetUserInfo.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoResult", scope = GetUserInfoResponse.class)
    public JAXBElement<UserInfoInBoth> createGetUserInfoResponseGetUserInfoResult(UserInfoInBoth value) {
        return new JAXBElement<UserInfoInBoth>(_GetUserInfoResponseGetUserInfoResult_QNAME, UserInfoInBoth.class, GetUserInfoResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfoForMOHE.class)
    public JAXBElement<String> createGetUserInfoForMOHEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfoForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = GetUserInfoForMOHE.class)
    public JAXBElement<String> createGetUserInfoForMOHEPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, GetUserInfoForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoForMOHEResult", scope = GetUserInfoForMOHEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoForMOHEResponseGetUserInfoForMOHEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoForMOHEResponseGetUserInfoForMOHEResult_QNAME, UserInfo.class, GetUserInfoForMOHEResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfoForMOE.class)
    public JAXBElement<String> createGetUserInfoForMOEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfoForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "Password", scope = GetUserInfoForMOE.class)
    public JAXBElement<String> createGetUserInfoForMOEPassword(String value) {
        return new JAXBElement<String>(_UserLoginPassword_QNAME, String.class, GetUserInfoForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoForMOEResult", scope = GetUserInfoForMOEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoForMOEResponseGetUserInfoForMOEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoForMOEResponseGetUserInfoForMOEResult_QNAME, UserInfo.class, GetUserInfoForMOEResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfoByUserName.class)
    public JAXBElement<String> createGetUserInfoByUserNameUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfoByUserName.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByUserNameResult", scope = GetUserInfoByUserNameResponse.class)
    public JAXBElement<UserInfoInBoth> createGetUserInfoByUserNameResponseGetUserInfoByUserNameResult(UserInfoInBoth value) {
        return new JAXBElement<UserInfoInBoth>(_GetUserInfoByUserNameResponseGetUserInfoByUserNameResult_QNAME, UserInfoInBoth.class, GetUserInfoByUserNameResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfoByUserNameForMOHE.class)
    public JAXBElement<String> createGetUserInfoByUserNameForMOHEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfoByUserNameForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByUserNameForMOHEResult", scope = GetUserInfoByUserNameForMOHEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoByUserNameForMOHEResponseGetUserInfoByUserNameForMOHEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoByUserNameForMOHEResponseGetUserInfoByUserNameForMOHEResult_QNAME, UserInfo.class, GetUserInfoByUserNameForMOHEResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "UserName", scope = GetUserInfoByUserNameForMOE.class)
    public JAXBElement<String> createGetUserInfoByUserNameForMOEUserName(String value) {
        return new JAXBElement<String>(_UserLoginUserName_QNAME, String.class, GetUserInfoByUserNameForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByUserNameForMOEResult", scope = GetUserInfoByUserNameForMOEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoByUserNameForMOEResponseGetUserInfoByUserNameForMOEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoByUserNameForMOEResponseGetUserInfoByUserNameForMOEResult_QNAME, UserInfo.class, GetUserInfoByUserNameForMOEResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "EmployeeID", scope = GetUserInfoByEmployeeID.class)
    public JAXBElement<String> createGetUserInfoByEmployeeIDEmployeeID(String value) {
        return new JAXBElement<String>(_GetUserInfoByEmployeeIDEmployeeID_QNAME, String.class, GetUserInfoByEmployeeID.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfoInBoth }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByEmployeeIDResult", scope = GetUserInfoByEmployeeIDResponse.class)
    public JAXBElement<UserInfoInBoth> createGetUserInfoByEmployeeIDResponseGetUserInfoByEmployeeIDResult(UserInfoInBoth value) {
        return new JAXBElement<UserInfoInBoth>(_GetUserInfoByEmployeeIDResponseGetUserInfoByEmployeeIDResult_QNAME, UserInfoInBoth.class, GetUserInfoByEmployeeIDResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "EmployeeID", scope = GetUserInfoByEmployeeIDForMOHE.class)
    public JAXBElement<String> createGetUserInfoByEmployeeIDForMOHEEmployeeID(String value) {
        return new JAXBElement<String>(_GetUserInfoByEmployeeIDEmployeeID_QNAME, String.class, GetUserInfoByEmployeeIDForMOHE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByEmployeeIDForMOHEResult", scope = GetUserInfoByEmployeeIDForMOHEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoByEmployeeIDForMOHEResponseGetUserInfoByEmployeeIDForMOHEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoByEmployeeIDForMOHEResponseGetUserInfoByEmployeeIDForMOHEResult_QNAME, UserInfo.class, GetUserInfoByEmployeeIDForMOHEResponse.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link String }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "EmployeeID", scope = GetUserInfoByEmployeeIDForMOE.class)
    public JAXBElement<String> createGetUserInfoByEmployeeIDForMOEEmployeeID(String value) {
        return new JAXBElement<String>(_GetUserInfoByEmployeeIDEmployeeID_QNAME, String.class, GetUserInfoByEmployeeIDForMOE.class, value);
    }

    /**
     * Create an instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     * 
     * @param value
     *     Java instance representing xml element's value.
     * @return
     *     the new instance of {@link JAXBElement }{@code <}{@link UserInfo }{@code >}
     */
    @XmlElementDecl(namespace = "http://tempuri.org/", name = "GetUserInfoByEmployeeIDForMOEResult", scope = GetUserInfoByEmployeeIDForMOEResponse.class)
    public JAXBElement<UserInfo> createGetUserInfoByEmployeeIDForMOEResponseGetUserInfoByEmployeeIDForMOEResult(UserInfo value) {
        return new JAXBElement<UserInfo>(_GetUserInfoByEmployeeIDForMOEResponseGetUserInfoByEmployeeIDForMOEResult_QNAME, UserInfo.class, GetUserInfoByEmployeeIDForMOEResponse.class, value);
    }

}
