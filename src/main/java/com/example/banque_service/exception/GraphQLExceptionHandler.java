package com.example.banque_service.exception;

import graphql.ErrorClassification;
import graphql.GraphQLError;
import graphql.language.SourceLocation;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;
import graphql.schema.DataFetchingEnvironment;

import java.util.List;

@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {

        // Nous allons personnaliser l'erreur pour ne retourner que le message de l'exception
        return new GraphQLError() {
            @Override
            public String getMessage() {
                return ex.getMessage(); // Récupère le message que nous avons défini dans le contrôleur (ex: "Compte X not found")
            }

            @Override
            public List<SourceLocation> getLocations() {
                return null;
            }

            @Override
            public ErrorClassification getErrorType() {
                // Ici, on peut retourner un code d'erreur spécifique, mais nous le laissons à null pour simplifier
                return null;
            }
        };
    }
}