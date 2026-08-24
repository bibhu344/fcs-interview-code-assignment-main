package com.fulfilment.application.monolith.fulfilments.api;

import com.fulfilment.application.monolith.fulfilments.Fulfilment;
import com.fulfilment.application.monolith.fulfilments.FulfilmentNotFoundException;
import com.fulfilment.application.monolith.fulfilments.FulfilmentService;
import com.fulfilment.application.monolith.fulfilments.FulfilmentValidationException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/fulfilments")
@RequestScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FulfilmentResource {

    private final FulfilmentService fulfilmentService;

    public FulfilmentResource(
            FulfilmentService fulfilmentService) {
        this.fulfilmentService = fulfilmentService;
    }

    @POST
    public Response associate(
            FulfilmentRequest request) {

        validateRequest(request);

        try {
            Fulfilment fulfilment =
                    fulfilmentService.associate(
                            request.storeId,
                            request.productId,
                            request.warehouseIdentifier);

            FulfilmentResponse response =
                    FulfilmentResponse.from(fulfilment);

            return Response.status(Response.Status.CREATED)
                    .entity(response)
                    .build();

        } catch (FulfilmentNotFoundException exception) {
            throw new NotFoundException(
                    exception.getMessage());

        } catch (FulfilmentValidationException exception) {
            throw new BadRequestException(
                    exception.getMessage());
        }
    }

    @GET
    @Transactional
    public List<FulfilmentResponse> findAll() {
        return fulfilmentService.findAll()
                .stream()
                .map(FulfilmentResponse::from)
                .toList();
    }

    private void validateRequest(
            FulfilmentRequest request) {

        if (request == null) {
            throw new BadRequestException(
                    "Request body is required");
        }

        if (request.storeId == null) {
            throw new BadRequestException(
                    "Store ID is required");
        }

        if (request.productId == null) {
            throw new BadRequestException(
                    "Product ID is required");
        }

        if (request.warehouseIdentifier == null
                || request.warehouseIdentifier.isBlank()) {

            throw new BadRequestException(
                    "Warehouse identifier is required");
        }

        request.warehouseIdentifier =
                request.warehouseIdentifier.trim();
    }
}