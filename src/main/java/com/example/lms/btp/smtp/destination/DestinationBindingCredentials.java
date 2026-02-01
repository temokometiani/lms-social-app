package com.example.lms.btp.smtp.destination;


import java.net.URI;

public record DestinationBindingCredentials(
        String clientid,
        String clientsecret,
        URI destinationUri,
        URI tokenUri
        ) {}