import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { PizzaModel } from '../../pizzas/domain/pizza.model';
import { ProductFilter } from '../domain/product-filters.model';
import {buildQueryParams} from '../utils/utils-filter';
import {map} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PizzaResourceService {

  httpClient = inject(HttpClient);

  getAllPizzas(filters?: ProductFilter) {

    const filtersParams = filters ? buildQueryParams(filters) : '';

    return this.httpClient.get<any[]>('http://localhost:8081/pizza/filtered_pizza'+ filtersParams)
      .pipe(
        map(pizzas=>
          pizzas.map(pizza => ({
            id: pizza.id.toString(),
            name: pizza.name,
            description: pizza.description,
            imageUrl: pizza.imageUrl,
            ingredients: pizza.ingredients,
            hotness: pizza.hotness,
            price: pizza.currencyValue?.price ?? 0,
          }))
        )
      );
  }
}
