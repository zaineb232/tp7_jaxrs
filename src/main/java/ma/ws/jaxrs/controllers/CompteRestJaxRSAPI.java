package ma.ws.jaxrs.controllers;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.Date;
import ma.ws.jaxrs.entities.Compte;
import ma.ws.jaxrs.repositories.CompteRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Path("/banque")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public class CompteRestJaxRSAPI {

	private final CompteRepository compteRepository;

	public CompteRestJaxRSAPI(CompteRepository compteRepository) {
		this.compteRepository = compteRepository;
	}

	@GET
	@Path("/comptes")
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public List<Compte> getComptes() {
		return compteRepository.findAll();
	}

	@GET
	@Path("/comptes/{id}")
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public Response getCompte(@PathParam("id") Long id) {
		Optional<Compte> optional = compteRepository.findById(id);
		return optional
			.map(Response::ok)
			.orElseGet(() -> Response.status(Response.Status.NOT_FOUND))
			.build();
	}

	@POST
	@Transactional
	@Path("/comptes")
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public Response addCompte(Compte compte, @Context UriInfo uriInfo) {
		compte.setId(null);
		if (compte.getDateCreation() == null) {
			compte.setDateCreation(new Date());
		}
		Compte saved = compteRepository.save(compte);
		URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(saved.getId())).build();
		return Response.created(location).entity(saved).build();
	}

	@PUT
	@Path("/comptes/{id}")
	@Transactional
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public Response updateCompte(@PathParam("id") Long id, Compte compte) {
		return compteRepository
			.findById(id)
			.map(existing -> {
				existing.setSolde(compte.getSolde());
				existing.setType(compte.getType());
				existing.setDateCreation(
					compte.getDateCreation() != null ? compte.getDateCreation() : existing.getDateCreation());
				Compte updated = compteRepository.save(existing);
				return Response.ok(updated).build();
			})
			.orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
	}

	@DELETE
	@Path("/comptes/{id}")
	@Transactional
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	public Response deleteCompte(@PathParam("id") Long id) {
		return compteRepository
			.findById(id)
			.map(compte -> {
				compteRepository.delete(compte);
				return Response.noContent().build();
			})
			.orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
	}
}

