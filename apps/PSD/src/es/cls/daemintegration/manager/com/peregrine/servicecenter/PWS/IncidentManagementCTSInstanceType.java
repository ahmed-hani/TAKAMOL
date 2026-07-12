/**
 * IncidentManagementCTSInstanceType.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class IncidentManagementCTSInstanceType  implements java.io.Serializable {
    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType category;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType openTime;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType openedBy;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType urgency;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType updateDate;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType assignmentGroup;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription description;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeSolution solution;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType company;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType title;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType status;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phase;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType area;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType subarea;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType source;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType impact;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType service;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contactServiceRecepient;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType endUserLocation;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phone;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType statusOpen;

    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType[] attachments;

    private java.lang.String query;  // attribute

    private java.lang.String uniquequery;  // attribute

    private java.lang.String recordid;  // attribute

    private java.lang.Long updatecounter;  // attribute

    public IncidentManagementCTSInstanceType() {
    }

    public IncidentManagementCTSInstanceType(
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType category,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType openTime,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType openedBy,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType urgency,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType updateDate,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType assignmentGroup,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription description,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeSolution solution,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType company,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType title,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType status,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phase,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType area,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType subarea,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType source,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType impact,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType service,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contactServiceRecepient,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType endUserLocation,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phone,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType statusOpen,
    		es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType[] attachments,
           java.lang.String query,
           java.lang.String uniquequery,
           java.lang.String recordid,
           java.lang.Long updatecounter) {
           this.incidentID = incidentID;
           this.category = category;
           this.openTime = openTime;
           this.openedBy = openedBy;
           this.urgency = urgency;
           this.updateDate = updateDate;
           this.assignmentGroup = assignmentGroup;
           this.description = description;
           this.solution = solution;
           this.contact = contact;
           this.company = company;
           this.title = title;
           this.status = status;
           this.phase = phase;
           this.area = area;
           this.subarea = subarea;
           this.source = source;
           this.impact = impact;
           this.service = service;
           this.contactServiceRecepient = contactServiceRecepient;
           this.endUserLocation = endUserLocation;
           this.phone = phone;
           this.statusOpen = statusOpen;
           this.attachments = attachments;
           this.query = query;
           this.uniquequery = uniquequery;
           this.recordid = recordid;
           this.updatecounter = updatecounter;
    }


    /**
     * Gets the incidentID value for this IncidentManagementCTSInstanceType.
     * 
     * @return incidentID
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getIncidentID() {
        return incidentID;
    }


    /**
     * Sets the incidentID value for this IncidentManagementCTSInstanceType.
     * 
     * @param incidentID
     */
    public void setIncidentID(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID) {
        this.incidentID = incidentID;
    }


    /**
     * Gets the category value for this IncidentManagementCTSInstanceType.
     * 
     * @return category
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getCategory() {
        return category;
    }


    /**
     * Sets the category value for this IncidentManagementCTSInstanceType.
     * 
     * @param category
     */
    public void setCategory(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType category) {
        this.category = category;
    }


    /**
     * Gets the openTime value for this IncidentManagementCTSInstanceType.
     * 
     * @return openTime
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType getOpenTime() {
        return openTime;
    }


    /**
     * Sets the openTime value for this IncidentManagementCTSInstanceType.
     * 
     * @param openTime
     */
    public void setOpenTime(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType openTime) {
        this.openTime = openTime;
    }


    /**
     * Gets the openedBy value for this IncidentManagementCTSInstanceType.
     * 
     * @return openedBy
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getOpenedBy() {
        return openedBy;
    }


    /**
     * Sets the openedBy value for this IncidentManagementCTSInstanceType.
     * 
     * @param openedBy
     */
    public void setOpenedBy(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType openedBy) {
        this.openedBy = openedBy;
    }


    /**
     * Gets the urgency value for this IncidentManagementCTSInstanceType.
     * 
     * @return urgency
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getUrgency() {
        return urgency;
    }


    /**
     * Sets the urgency value for this IncidentManagementCTSInstanceType.
     * 
     * @param urgency
     */
    public void setUrgency(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType urgency) {
        this.urgency = urgency;
    }


    /**
     * Gets the updateDate value for this IncidentManagementCTSInstanceType.
     * 
     * @return updateDate
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType getUpdateDate() {
        return updateDate;
    }


    /**
     * Sets the updateDate value for this IncidentManagementCTSInstanceType.
     * 
     * @param updateDate
     */
    public void setUpdateDate(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType updateDate) {
        this.updateDate = updateDate;
    }


    /**
     * Gets the assignmentGroup value for this IncidentManagementCTSInstanceType.
     * 
     * @return assignmentGroup
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getAssignmentGroup() {
        return assignmentGroup;
    }


    /**
     * Sets the assignmentGroup value for this IncidentManagementCTSInstanceType.
     * 
     * @param assignmentGroup
     */
    public void setAssignmentGroup(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType assignmentGroup) {
        this.assignmentGroup = assignmentGroup;
    }


    /**
     * Gets the description value for this IncidentManagementCTSInstanceType.
     * 
     * @return description
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription getDescription() {
        return description;
    }


    /**
     * Sets the description value for this IncidentManagementCTSInstanceType.
     * 
     * @param description
     */
    public void setDescription(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription description) {
        this.description = description;
    }


    /**
     * Gets the solution value for this IncidentManagementCTSInstanceType.
     * 
     * @return solution
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeSolution getSolution() {
        return solution;
    }


    /**
     * Sets the solution value for this IncidentManagementCTSInstanceType.
     * 
     * @param solution
     */
    public void setSolution(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeSolution solution) {
        this.solution = solution;
    }


    /**
     * Gets the contact value for this IncidentManagementCTSInstanceType.
     * 
     * @return contact
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getContact() {
        return contact;
    }


    /**
     * Sets the contact value for this IncidentManagementCTSInstanceType.
     * 
     * @param contact
     */
    public void setContact(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact) {
        this.contact = contact;
    }


    /**
     * Gets the company value for this IncidentManagementCTSInstanceType.
     * 
     * @return company
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getCompany() {
        return company;
    }


    /**
     * Sets the company value for this IncidentManagementCTSInstanceType.
     * 
     * @param company
     */
    public void setCompany(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType company) {
        this.company = company;
    }


    /**
     * Gets the title value for this IncidentManagementCTSInstanceType.
     * 
     * @return title
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getTitle() {
        return title;
    }


    /**
     * Sets the title value for this IncidentManagementCTSInstanceType.
     * 
     * @param title
     */
    public void setTitle(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType title) {
        this.title = title;
    }


    /**
     * Gets the status value for this IncidentManagementCTSInstanceType.
     * 
     * @return status
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getStatus() {
        return status;
    }


    /**
     * Sets the status value for this IncidentManagementCTSInstanceType.
     * 
     * @param status
     */
    public void setStatus(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType status) {
        this.status = status;
    }


    /**
     * Gets the phase value for this IncidentManagementCTSInstanceType.
     * 
     * @return phase
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getPhase() {
        return phase;
    }


    /**
     * Sets the phase value for this IncidentManagementCTSInstanceType.
     * 
     * @param phase
     */
    public void setPhase(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phase) {
        this.phase = phase;
    }


    /**
     * Gets the area value for this IncidentManagementCTSInstanceType.
     * 
     * @return area
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getArea() {
        return area;
    }


    /**
     * Sets the area value for this IncidentManagementCTSInstanceType.
     * 
     * @param area
     */
    public void setArea(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType area) {
        this.area = area;
    }


    /**
     * Gets the subarea value for this IncidentManagementCTSInstanceType.
     * 
     * @return subarea
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getSubarea() {
        return subarea;
    }


    /**
     * Sets the subarea value for this IncidentManagementCTSInstanceType.
     * 
     * @param subarea
     */
    public void setSubarea(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType subarea) {
        this.subarea = subarea;
    }


    /**
     * Gets the source value for this IncidentManagementCTSInstanceType.
     * 
     * @return source
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getSource() {
        return source;
    }


    /**
     * Sets the source value for this IncidentManagementCTSInstanceType.
     * 
     * @param source
     */
    public void setSource(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType source) {
        this.source = source;
    }


    /**
     * Gets the impact value for this IncidentManagementCTSInstanceType.
     * 
     * @return impact
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getImpact() {
        return impact;
    }


    /**
     * Sets the impact value for this IncidentManagementCTSInstanceType.
     * 
     * @param impact
     */
    public void setImpact(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType impact) {
        this.impact = impact;
    }


    /**
     * Gets the service value for this IncidentManagementCTSInstanceType.
     * 
     * @return service
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getService() {
        return service;
    }


    /**
     * Sets the service value for this IncidentManagementCTSInstanceType.
     * 
     * @param service
     */
    public void setService(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType service) {
        this.service = service;
    }


    /**
     * Gets the contactServiceRecepient value for this IncidentManagementCTSInstanceType.
     * 
     * @return contactServiceRecepient
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getContactServiceRecepient() {
        return contactServiceRecepient;
    }


    /**
     * Sets the contactServiceRecepient value for this IncidentManagementCTSInstanceType.
     * 
     * @param contactServiceRecepient
     */
    public void setContactServiceRecepient(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contactServiceRecepient) {
        this.contactServiceRecepient = contactServiceRecepient;
    }


    /**
     * Gets the endUserLocation value for this IncidentManagementCTSInstanceType.
     * 
     * @return endUserLocation
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getEndUserLocation() {
        return endUserLocation;
    }


    /**
     * Sets the endUserLocation value for this IncidentManagementCTSInstanceType.
     * 
     * @param endUserLocation
     */
    public void setEndUserLocation(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType endUserLocation) {
        this.endUserLocation = endUserLocation;
    }


    /**
     * Gets the phone value for this IncidentManagementCTSInstanceType.
     * 
     * @return phone
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getPhone() {
        return phone;
    }


    /**
     * Sets the phone value for this IncidentManagementCTSInstanceType.
     * 
     * @param phone
     */
    public void setPhone(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType phone) {
        this.phone = phone;
    }


    /**
     * Gets the statusOpen value for this IncidentManagementCTSInstanceType.
     * 
     * @return statusOpen
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getStatusOpen() {
        return statusOpen;
    }


    /**
     * Sets the statusOpen value for this IncidentManagementCTSInstanceType.
     * 
     * @param statusOpen
     */
    public void setStatusOpen(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType statusOpen) {
        this.statusOpen = statusOpen;
    }


    /**
     * Gets the attachments value for this IncidentManagementCTSInstanceType.
     * 
     * @return attachments
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType[] getAttachments() {
        return attachments;
    }


    /**
     * Sets the attachments value for this IncidentManagementCTSInstanceType.
     * 
     * @param attachments
     */
    public void setAttachments(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType[] attachments) {
        this.attachments = attachments;
    }


    /**
     * Gets the query value for this IncidentManagementCTSInstanceType.
     * 
     * @return query
     */
    public java.lang.String getQuery() {
        return query;
    }


    /**
     * Sets the query value for this IncidentManagementCTSInstanceType.
     * 
     * @param query
     */
    public void setQuery(java.lang.String query) {
        this.query = query;
    }


    /**
     * Gets the uniquequery value for this IncidentManagementCTSInstanceType.
     * 
     * @return uniquequery
     */
    public java.lang.String getUniquequery() {
        return uniquequery;
    }


    /**
     * Sets the uniquequery value for this IncidentManagementCTSInstanceType.
     * 
     * @param uniquequery
     */
    public void setUniquequery(java.lang.String uniquequery) {
        this.uniquequery = uniquequery;
    }


    /**
     * Gets the recordid value for this IncidentManagementCTSInstanceType.
     * 
     * @return recordid
     */
    public java.lang.String getRecordid() {
        return recordid;
    }


    /**
     * Sets the recordid value for this IncidentManagementCTSInstanceType.
     * 
     * @param recordid
     */
    public void setRecordid(java.lang.String recordid) {
        this.recordid = recordid;
    }


    /**
     * Gets the updatecounter value for this IncidentManagementCTSInstanceType.
     * 
     * @return updatecounter
     */
    public java.lang.Long getUpdatecounter() {
        return updatecounter;
    }


    /**
     * Sets the updatecounter value for this IncidentManagementCTSInstanceType.
     * 
     * @param updatecounter
     */
    public void setUpdatecounter(java.lang.Long updatecounter) {
        this.updatecounter = updatecounter;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncidentManagementCTSInstanceType)) return false;
        IncidentManagementCTSInstanceType other = (IncidentManagementCTSInstanceType) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.incidentID==null && other.getIncidentID()==null) || 
             (this.incidentID!=null &&
              this.incidentID.equals(other.getIncidentID()))) &&
            ((this.category==null && other.getCategory()==null) || 
             (this.category!=null &&
              this.category.equals(other.getCategory()))) &&
            ((this.openTime==null && other.getOpenTime()==null) || 
             (this.openTime!=null &&
              this.openTime.equals(other.getOpenTime()))) &&
            ((this.openedBy==null && other.getOpenedBy()==null) || 
             (this.openedBy!=null &&
              this.openedBy.equals(other.getOpenedBy()))) &&
            ((this.urgency==null && other.getUrgency()==null) || 
             (this.urgency!=null &&
              this.urgency.equals(other.getUrgency()))) &&
            ((this.updateDate==null && other.getUpdateDate()==null) || 
             (this.updateDate!=null &&
              this.updateDate.equals(other.getUpdateDate()))) &&
            ((this.assignmentGroup==null && other.getAssignmentGroup()==null) || 
             (this.assignmentGroup!=null &&
              this.assignmentGroup.equals(other.getAssignmentGroup()))) &&
            ((this.description==null && other.getDescription()==null) || 
             (this.description!=null &&
              this.description.equals(other.getDescription()))) &&
            ((this.solution==null && other.getSolution()==null) || 
             (this.solution!=null &&
              this.solution.equals(other.getSolution()))) &&
            ((this.contact==null && other.getContact()==null) || 
             (this.contact!=null &&
              this.contact.equals(other.getContact()))) &&
            ((this.company==null && other.getCompany()==null) || 
             (this.company!=null &&
              this.company.equals(other.getCompany()))) &&
            ((this.title==null && other.getTitle()==null) || 
             (this.title!=null &&
              this.title.equals(other.getTitle()))) &&
            ((this.status==null && other.getStatus()==null) || 
             (this.status!=null &&
              this.status.equals(other.getStatus()))) &&
            ((this.phase==null && other.getPhase()==null) || 
             (this.phase!=null &&
              this.phase.equals(other.getPhase()))) &&
            ((this.area==null && other.getArea()==null) || 
             (this.area!=null &&
              this.area.equals(other.getArea()))) &&
            ((this.subarea==null && other.getSubarea()==null) || 
             (this.subarea!=null &&
              this.subarea.equals(other.getSubarea()))) &&
            ((this.source==null && other.getSource()==null) || 
             (this.source!=null &&
              this.source.equals(other.getSource()))) &&
            ((this.impact==null && other.getImpact()==null) || 
             (this.impact!=null &&
              this.impact.equals(other.getImpact()))) &&
            ((this.service==null && other.getService()==null) || 
             (this.service!=null &&
              this.service.equals(other.getService()))) &&
            ((this.contactServiceRecepient==null && other.getContactServiceRecepient()==null) || 
             (this.contactServiceRecepient!=null &&
              this.contactServiceRecepient.equals(other.getContactServiceRecepient()))) &&
            ((this.endUserLocation==null && other.getEndUserLocation()==null) || 
             (this.endUserLocation!=null &&
              this.endUserLocation.equals(other.getEndUserLocation()))) &&
            ((this.phone==null && other.getPhone()==null) || 
             (this.phone!=null &&
              this.phone.equals(other.getPhone()))) &&
            ((this.statusOpen==null && other.getStatusOpen()==null) || 
             (this.statusOpen!=null &&
              this.statusOpen.equals(other.getStatusOpen()))) &&
            ((this.attachments==null && other.getAttachments()==null) || 
             (this.attachments!=null &&
              java.util.Arrays.equals(this.attachments, other.getAttachments()))) &&
            ((this.query==null && other.getQuery()==null) || 
             (this.query!=null &&
              this.query.equals(other.getQuery()))) &&
            ((this.uniquequery==null && other.getUniquequery()==null) || 
             (this.uniquequery!=null &&
              this.uniquequery.equals(other.getUniquequery()))) &&
            ((this.recordid==null && other.getRecordid()==null) || 
             (this.recordid!=null &&
              this.recordid.equals(other.getRecordid()))) &&
            ((this.updatecounter==null && other.getUpdatecounter()==null) || 
             (this.updatecounter!=null &&
              this.updatecounter.equals(other.getUpdatecounter())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = 1;
        if (getIncidentID() != null) {
            _hashCode += getIncidentID().hashCode();
        }
        if (getCategory() != null) {
            _hashCode += getCategory().hashCode();
        }
        if (getOpenTime() != null) {
            _hashCode += getOpenTime().hashCode();
        }
        if (getOpenedBy() != null) {
            _hashCode += getOpenedBy().hashCode();
        }
        if (getUrgency() != null) {
            _hashCode += getUrgency().hashCode();
        }
        if (getUpdateDate() != null) {
            _hashCode += getUpdateDate().hashCode();
        }
        if (getAssignmentGroup() != null) {
            _hashCode += getAssignmentGroup().hashCode();
        }
        if (getDescription() != null) {
            _hashCode += getDescription().hashCode();
        }
        if (getSolution() != null) {
            _hashCode += getSolution().hashCode();
        }
        if (getContact() != null) {
            _hashCode += getContact().hashCode();
        }
        if (getCompany() != null) {
            _hashCode += getCompany().hashCode();
        }
        if (getTitle() != null) {
            _hashCode += getTitle().hashCode();
        }
        if (getStatus() != null) {
            _hashCode += getStatus().hashCode();
        }
        if (getPhase() != null) {
            _hashCode += getPhase().hashCode();
        }
        if (getArea() != null) {
            _hashCode += getArea().hashCode();
        }
        if (getSubarea() != null) {
            _hashCode += getSubarea().hashCode();
        }
        if (getSource() != null) {
            _hashCode += getSource().hashCode();
        }
        if (getImpact() != null) {
            _hashCode += getImpact().hashCode();
        }
        if (getService() != null) {
            _hashCode += getService().hashCode();
        }
        if (getContactServiceRecepient() != null) {
            _hashCode += getContactServiceRecepient().hashCode();
        }
        if (getEndUserLocation() != null) {
            _hashCode += getEndUserLocation().hashCode();
        }
        if (getPhone() != null) {
            _hashCode += getPhone().hashCode();
        }
        if (getStatusOpen() != null) {
            _hashCode += getStatusOpen().hashCode();
        }
        if (getAttachments() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachments());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachments(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getQuery() != null) {
            _hashCode += getQuery().hashCode();
        }
        if (getUniquequery() != null) {
            _hashCode += getUniquequery().hashCode();
        }
        if (getRecordid() != null) {
            _hashCode += getRecordid().hashCode();
        }
        if (getUpdatecounter() != null) {
            _hashCode += getUpdatecounter().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IncidentManagementCTSInstanceType.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSInstanceType"));
        org.apache.axis.description.AttributeDesc attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("query");
        attrField.setXmlName(new javax.xml.namespace.QName("", "query"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("uniquequery");
        attrField.setXmlName(new javax.xml.namespace.QName("", "uniquequery"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("recordid");
        attrField.setXmlName(new javax.xml.namespace.QName("", "recordid"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("updatecounter");
        attrField.setXmlName(new javax.xml.namespace.QName("", "updatecounter"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        typeDesc.addFieldDesc(attrField);
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incidentID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("category");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Category"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("openTime");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "OpenTime"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "DateTimeType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("openedBy");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "OpenedBy"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("urgency");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Urgency"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("updateDate");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "UpdateDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "DateTimeType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("assignmentGroup");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "AssignmentGroup"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("description");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Description"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">IncidentManagementCTSInstanceType>Description"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("solution");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Solution"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">IncidentManagementCTSInstanceType>Solution"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contact");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Contact"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("company");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Company"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("title");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Title"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("status");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Status"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("phase");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Phase"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("area");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Area"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("subarea");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Subarea"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("source");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Source"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("impact");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Impact"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("service");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Service"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contactServiceRecepient");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "ContactServiceRecepient"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("endUserLocation");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "EndUserLocation"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("phone");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Phone"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("statusOpen");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "StatusOpen"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachments");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "attachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "AttachmentType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setItemQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "attachment"));
        typeDesc.addFieldDesc(elemField);
    }

    /**
     * Return type metadata object
     */
    public static org.apache.axis.description.TypeDesc getTypeDesc() {
        return typeDesc;
    }

    /**
     * Get Custom Serializer
     */
    public static org.apache.axis.encoding.Serializer getSerializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanSerializer(
            _javaType, _xmlType, typeDesc);
    }

    /**
     * Get Custom Deserializer
     */
    public static org.apache.axis.encoding.Deserializer getDeserializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanDeserializer(
            _javaType, _xmlType, typeDesc);
    }

}
