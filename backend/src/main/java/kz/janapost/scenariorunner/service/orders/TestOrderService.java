package kz.janapost.scenariorunner.service.orders;

import kz.janapost.scenariorunner.domain.*;
import kz.janapost.scenariorunner.domain.orders.TestOrder;
import kz.janapost.scenariorunner.dto.StepResult;
import kz.janapost.scenariorunner.engine.HttpStepExecutor;
import kz.janapost.scenariorunner.service.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.*;
import java.math.BigDecimal;
import java.net.URI;

@Service
public class TestOrderService {
    private final IntegrationService integrations;
    private final OrderPayloadAdapter adapter;
    private final MerchantRequestSigner signer;
    private final HttpStepExecutor executor;
    private final String aliUrl;
    private final String temuUrl;
    public TestOrderService(IntegrationService integrations, OrderPayloadAdapter adapter, MerchantRequestSigner signer, HttpStepExecutor executor,
        @Value("${orders.ali1688.url:http://81.70.59.214:8443/all/ali1688/consolidation/receive/event}") String aliUrl,
        @Value("${orders.temu.url:https://api-dev.janatest.kz/second-delivery/public/test/bean}") String temuUrl) {
        this.integrations=integrations; this.adapter=adapter; this.signer=signer; this.executor=executor;
        this.aliUrl=validateUrl(aliUrl); this.temuUrl=validateUrl(temuUrl);
    }
    public record Target(String id,String name,String format,String endpoint,boolean available) {}
    public record OrderRequest(@NotBlank String targetId,@NotNull @Valid TestOrder order) {}
    public record Preview(String targetId,String endpoint,Object payload) {}
    public record Submission(String mailNo,String endpoint,Object payload,StepResult response) {}

    public List<Target> targets() {
        var result = new ArrayList<Target>();
        result.add(new Target("ALI1688","Ali1688","ALI1688",aliUrl,true));
        result.add(new Target("TEMU","Temu","TEMU",temuUrl,true));
        for(var i:integrations.findAll()) result.add(new Target("integration:"+i.getId(),i.getName(),"MERCHANT",i.getBaseUrl(),i.getVerifiedAt()!=null));
        return result;
    }
    public TestOrder generate() {
        String suffix=UUID.randomUUID().toString().replace("-","").substring(0,12).toUpperCase();
        return new TestOrder("JPTEST"+suffix,Long.toString(System.currentTimeMillis())+String.format("%04d",java.util.concurrent.ThreadLocalRandom.current().nextInt(10000)),System.currentTimeMillis(),
            new TestOrder.Buyer("TEST"+suffix,"Test Buyer "+suffix.substring(0,4),"+77000000000"),
            new TestOrder.Address("KZ","Almaty","Almaty","Test district","Test street","1","050000"),
            TestOrder.DeliveryType.STATION,TestOrder.TransportMethod.AIR,"JP01",new BigDecimal("0.4"),
            List.of(new TestOrder.Item("TEST-SKU-001","Test headphones","Electronics",1,new BigDecimal("3900"),"KZT")));
    }
    public Preview preview(OrderRequest request) {
        Target target=target(request.targetId());
        return new Preview(target.id(),target.endpoint(),adapter.adapt(OrderPayloadAdapter.Format.valueOf(target.format()),request.order()));
    }
    public Submission send(OrderRequest request) {
        Preview preview=preview(request);
        HttpRequestSpec spec=new HttpRequestSpec(); spec.setMethod("POST"); spec.setUrl(preview.endpoint()); spec.setBody(preview.payload());
        spec.setHeaders(Map.of("Content-Type","application/json"));
        if(request.targetId().startsWith("integration:")) {
            var i=integrations.findById(request.targetId().substring("integration:".length()));
            spec.setHeaders(signer.headers(i.getName(),i.getSecret(),preview.payload(),System.currentTimeMillis()));
        }
        Step step=new Step(); step.setName("Create test order"); step.setType(StepType.HTTP_REQUEST); step.setRequest(spec);
        return new Submission(request.order().mailNo(),preview.endpoint(),preview.payload(),executor.execute(step));
    }
    private Target target(String id) {
        if("ALI1688".equals(id)) return new Target(id,"Ali1688",id,aliUrl,true);
        if("TEMU".equals(id)) return new Target(id,"Temu",id,temuUrl,true);
        if(id!=null && id.startsWith("integration:")) {
            var i=integrations.findById(id.substring("integration:".length()));
            if(i.getVerifiedAt()==null) throw new IllegalArgumentException("Re-register this integration with a signed ping before sending orders");
            return new Target(id,i.getName(),"MERCHANT",i.getBaseUrl(),true);
        }
        throw new IllegalArgumentException("Unknown order target");
    }
    private String validateUrl(String url) {
        URI uri=URI.create(url);
        if(!Set.of("http","https").contains(uri.getScheme()) || uri.getHost()==null) throw new IllegalArgumentException("Invalid order endpoint configuration");
        return url;
    }
}
