@XmlSchema(
    namespace = "http://coworkingjungle.com/xml/booking",
    elementFormDefault = XmlNsForm.QUALIFIED,
    xmlns = { @XmlNs(prefix = "cb", namespaceURI = "http://coworkingjungle.com/xml/booking") })
package com.coworkingjungle.xml;

import jakarta.xml.bind.annotation.XmlNs;
import jakarta.xml.bind.annotation.XmlNsForm;
import jakarta.xml.bind.annotation.XmlSchema;