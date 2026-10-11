package com.donatrack.servicioincentivos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RankingQuery {

  @Builder.Default
  private Integer page = 1;

  @Builder.Default
  private Integer size = 10;
}
