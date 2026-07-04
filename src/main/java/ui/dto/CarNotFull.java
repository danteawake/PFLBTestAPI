package ui.dto;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CarNotFull {
    @SerializedName("Engine_Type")
    String engineType;
    @SerializedName("Model")
    String model;
    @SerializedName("Mark")
    String mark;
}
