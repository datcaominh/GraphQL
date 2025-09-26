package com.example.graphql.servlet;

import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import graphql.*;
import graphql.schema.GraphQLSchema;
import graphql.schema.idl.*;

@WebServlet("/graphql")
public class GraphServlet extends HttpServlet {
    private transient GraphQL graphQL;

    @Override
    public void init() {
        try {
            String sdl = new String(getServletContext().getResourceAsStream("/graphql/schema.graphqls").readAllBytes());
            TypeDefinitionRegistry typeRegistry = new SchemaParser().parse(sdl);
            RuntimeWiring wiring = RuntimeWiring.newRuntimeWiring()
                // TODO: add resolvers here
                .build();
            GraphQLSchema schema = new SchemaGenerator().makeExecutableSchema(typeRegistry, wiring);
            this.graphQL = GraphQL.newGraphQL(schema).build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        GraphQLRequest gqlReq = mapper.readValue(req.getInputStream(), GraphQLRequest.class);
        ExecutionResult result = graphQL.execute(gqlReq.getQuery());
        resp.setContentType("application/json");
        mapper.writeValue(resp.getWriter(), result.toSpecification());
    }

    static class GraphQLRequest {
        private String query;
        public String getQuery() { return query; }
        public void setQuery(String query) { this.query = query; }
    }
}
