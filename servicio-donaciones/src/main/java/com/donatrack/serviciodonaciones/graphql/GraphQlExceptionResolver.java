package com.donatrack.serviciodonaciones.graphql;

import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.exceptions.DonanteNullException;
import com.donatrack.serviciodonaciones.exceptions.EntidadBeneficiariaNullException;
import com.donatrack.serviciodonaciones.exceptions.UnauthorizedAccessException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.jspecify.annotations.NonNull;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Traduce excepciones de dominio y autorización a errores GraphQL controlados
 * ({@code FORBIDDEN} / {@code NOT_FOUND}).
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
    if (ex instanceof EntidadBeneficiariaNullException
        || ex instanceof DonanteNullException
        || ex instanceof DonacionNullException) {
      return GraphqlErrorBuilder.newError(env)
          .errorType(ErrorType.NOT_FOUND)
          .message(ex.getMessage())
          .build();
    }
    return null;
  }
}
