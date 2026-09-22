package kz.janapost.scenariorunner.service.orders;

import kz.janapost.scenariorunner.domain.orders.TestOrder;
import org.springframework.stereotype.Component;
import java.util.*;
import java.math.BigDecimal;

@Component
public class OrderPayloadAdapter {
    public enum Format { ALI1688, TEMU, MERCHANT }

    public Map<String, Object> adapt(Format format, TestOrder o) {
        if (o.deliveryType() == TestOrder.DeliveryType.STATION && (o.stationCode() == null || o.stationCode().isBlank()))
            throw new IllegalArgumentException("Station code is required for station delivery");
        return switch(format) {
            case ALI1688 -> ali1688(o);
            case TEMU -> temu(o);
            case MERCHANT -> merchant(o);
        };
    }
    private Map<String,Object> ali1688(TestOrder o) {
        var entries = o.items().stream().map(i -> map("orderId",o.orderId(),"orderStatus","","categoryId","",
            "categoryName",i.category(),"skuId",i.sku(),"skuInfo",i.name(),"auctionId","","auctionTitle",i.name(),
            "auctionPictUrl","","actualFee",i.price().toPlainString(),"buyAmout",Integer.toString(i.quantity()))).toList();
        var items = o.items().stream().map(i -> map("actualPayFee",i.price(),"auctionTitle",i.name(),"categoryName",i.category(),
            "pictureUrl","","quantity",i.quantity(),"skuId",i.sku(),"skuName",i.name(),"specItemList",List.of())).toList();
        var numericId = new java.math.BigInteger(o.orderId());
        var entryIds = java.util.stream.IntStream.range(0,o.items().size()).mapToObj(i -> numericId.add(java.math.BigInteger.valueOf(i))).toList();
        return map("buyerUserParam",map("buyerUserId",o.buyer().id(),"username",o.buyer().name(),"phone",o.buyer().phone()),
            "tradeOrderId",numericId,"tradeOrderEntryIds",entryIds,"action","INBOUND_NOTIFY","actionTime",o.timestamp(),
            "mailNo",o.mailNo(),"source","LOCAL","cpCode","STO","platform","JANA","deliveryType",o.deliveryType().name(),
            "transportMethod",o.transportMethod().name(),"receiverAddress",map("regionName",o.address().country(),
            "provinceName",o.address().province(),"cityName",o.address().city(),"areaName",text(o.address().district()),
            "detailAddress",address(o)),"selfPickupStationCode",text(o.stationCode()),"itemList",items,"attributes","{}",
            "packageQuantity",items.size(),"create",map("sourceOrderId",o.orderId(),"logisticsOrderCode",o.mailNo(),
            "countryCode",o.address().country(),"storageAddr",address(o),"orderEntries",entries,"packageQuantity",items.size(),"buyerOpenUid",o.buyer().id()));
    }
    private Map<String,Object> temu(TestOrder o) {
        var items = o.items().stream().map(i -> map("itemName",i.name(),"exportTotalPayment",i.price().toPlainString(),
            "exportCurrency",i.currency(),"itemQuantity",i.quantity(),"itemLinkUrl","","tnCode",i.sku(),"itemNameRu",i.name(),"categoryNameRu",i.category())).toList();
        var result = map("logisticsCode",o.mailNo(),"merchantId","111","consoType","DIRECT","destCountry",o.address().country(),
            "roadType",o.transportMethod()==TestOrder.TransportMethod.AIR?"Air":"Ground","itemLanguage","en",
            "packageInfo",map("weight",o.weightKg().multiply(BigDecimal.valueOf(1000))),
            "buyerDetail",map("name",o.buyer().name(),"telePhone",o.buyer().phone(),"country",o.address().country(),
            "province",o.address().province(),"city",o.address().city(),"district",text(o.address().district()),"detailAddress",address(o),"postCode",text(o.address().postCode())),
            "timestamp",o.timestamp(),"type","create","packageQuantity",items.size(),"isSecondDelivery",true,"items",items);
        if(o.deliveryType()==TestOrder.DeliveryType.STATION) result.put("stationCode",o.stationCode());
        return result;
    }
    private Map<String,Object> merchant(TestOrder o) {
        var cargo = o.items().stream().map(i -> map("name",i.name(),"categoryName",i.category(),"categoryId",i.sku(),
            "lang","EN","quantity",i.quantity(),"weight",0,"volume",0,"currency",i.currency(),"price",i.price(),"picUrl","")).toList();
        return map("type","Async","params",map("stationCode",text(o.stationCode()),"deliveryType",o.deliveryType()==TestOrder.DeliveryType.STATION?"Station":"Door",
            "clientInfo",map("fullName",o.buyer().name(),"country",o.address().country(),"phone",o.buyer().phone(),
            "province",o.address().province(),"city",o.address().city(),"district",text(o.address().district()),"street",o.address().street(),"home",o.address().home(),"postCode",text(o.address().postCode())),
            "orderInfo",map("mailNo",o.mailNo(),"weight",o.weightKg(),"cargoList",cargo)));
    }
    private String address(TestOrder o) { return o.address().street()+" "+o.address().home(); }
    private String text(String value) { return value==null?"":value; }
    private Map<String,Object> map(Object... pairs) {
        Map<String,Object> result=new LinkedHashMap<>();
        for(int i=0;i<pairs.length;i+=2) result.put((String)pairs[i],pairs[i+1]);
        return result;
    }
}
