package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.jspecify.annotations.NonNull;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Traduce excepciones de autorización de dominio a errores GraphQL {@code FORBIDDEN}.
 */
@Component
public class GraphQlExceptionResolver extends DataFetcherExceptionResolverAdapter {

  @Override
  protected GraphQLError resolveToSingleError(
      @NonNull Throwable ex,
      @NonNull DataFetchingEnvironment env) {
    if (ex instanceof UnauthorizedAccessException) {
      return GraphqlErrorBuilder.newError(env)
          .errorType(ErrorType.FORBIDDEN)
          .message(ex.getMessage())
          .build();
    }
    return null;
  }
}
