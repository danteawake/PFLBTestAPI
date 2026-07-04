package ui.dto;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class Car {
    @SerializedName("Engine_Type")
    String engineType;
    @SerializedName("Model")
    String model;
    @SerializedName("Mark")
    String mark;
    @SerializedName("Price")
    Double price;
}
