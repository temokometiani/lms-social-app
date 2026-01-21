package com.example.lms.smtp.destination;


import java.net.URI;

public record DestinationBindingCredentials(
        String clientid,
        String clientsecret,
        URI destinationUri,
        URI tokenUri
        ) {}