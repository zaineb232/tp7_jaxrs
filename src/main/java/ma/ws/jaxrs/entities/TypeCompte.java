package ma.ws.jaxrs.entities;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

@XmlType(name = "typeCompte")
@XmlEnum(String.class)
public enum TypeCompte {
	COURANT,
	EPARGNE
}

