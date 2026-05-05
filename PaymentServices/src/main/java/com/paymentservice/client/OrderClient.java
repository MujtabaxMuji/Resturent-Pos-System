package com.paymentservice.client;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderClient {

    private final RestTemplate template;
    public OrderClient(RestTemplate template){
        this.template=template;
    }

    public void changeOrderStatus(Long orderId,String status){

        String url = "http://localhost:8082/api/orders/" + orderId + "/status?status=" + status;
        template.put(url,null);
        System.out.println("Update Order via Rest: " +orderId);
    }
}
