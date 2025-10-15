import {ProductFilter} from '../domain/product-filters.model';

export function buildQueryParams(
  filters: ProductFilter,
  includeQuestionMark = true
): string {
  const parts: string[] = [];

  for (const key in filters) {
    const { value, matchMode } = filters[key];
    if (value == null) continue;  // skip null or undefined

    // Build the parameter key including the operator
    const paramKey = `${key}[${matchMode}]`;

    // Encode full key and value
    const encodedKey = encodeURIComponent(paramKey);
    const encodedValue = encodeURIComponent(value);

    parts.push(`${encodedKey}=${encodedValue}`);
  }

  if (parts.length === 0) return "";
  return includeQuestionMark ? `?${parts.join("&")}` : parts.join("&");
}
