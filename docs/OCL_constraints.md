# OCL constraints and where each one is enforced

| # | Constraint | Where enforced |
|---|---|---|
| 1 | `context User inv uniqueEmail: User.allInstances()->isUnique(email)` (same for phone) | `UserService.createUserWithRole()` (called by `register()` / `createEmployee()`) & `updateProfile()` / `updateUserByAdmin()` checks (409) + DB `UNIQUE` on `users.email`, `users.phone` |
| 2 | `context UserService::login pre activeAccount: self.active = true` | `UserService.login()` (403) |
| 3 | `context UserService::setActive pre notSelf: targetId <> actingAdminId` | `UserService.setActive()` (409) |
| 4 | `context ProductOption::changePrice(newPrice) pre positivePrice: newPrice > 0` | `@Positive` on `OptionRequest`/`PriceRequest` + `ProductOption.changePrice()` (400) |
| 5 | `context ProductOption inv uniqueOption: (game, platform, accountType) is unique` | `CatalogService.addOption()` (409) + DB `UNIQUE(game_id, platform, account_type)` |
| 6 | `context InventoryItem::reserve(orderId, until) pre isAvailable: self.status = AVAILABLE` / `post reserved: self.status = RESERVED and self.reservedOrderId = orderId` | `InventoryItem.reserve()` (409) + `lockAvailable()` row lock |
| 7 | `context ReserveRequest.Line inv positiveQuantity: self.quantity > 0` | `@Min(1)` on `ReserveRequest.Line` (400) |
| 8 | `context InventoryService::reserve post allReserved: result.items->size() = quantity` | `InventoryService.reserve()` throws 409 + rolls back if stock is short |
| 9 | `context Discount inv percentageRange: self.percentage > 0 and self.percentage <= 100` (BR-10); `inv validPeriod: endDate >= startDate` | `@DecimalMin/@DecimalMax` on `DiscountRequest` + `Discount.set()` (400) |
| 10 | `context Discount::applyTo(amount) pre valid: self.isValidOn(today)` (BR-09) | `Discount.applyTo()` (409) |
| 11 | `context Order inv nonNegativeTotal: self.totalAmount >= 0` (BR-11) | `Order.calculateTotal()` clamps at 0 |
| 12 | `context Order::markPaid pre payable: status = PENDING_PAYMENT or PAYMENT_PROCESSING` (BR-04) | `Order.markPaid()` (409), called under a row lock from `OrderService.applyPaymentResult()` |
| 13 | `context Order::claimBy(employeeId) pre inPool: status = AWAITING_DELIVERY` / `post claimed: status = IN_DELIVERY` (BR-05) | `Order.claimBy()` (409) + `OrderRepository.findForUpdate()` pessimistic lock |
| 14 | `context CartItem inv validQuantity: quantity >= 1 and quantity <= 10` | `@Min/@Max` on `CartItemRequest` + `CartItem.changeQuantity()` (400) |
| 15 | `context Payment inv positiveAmount: self.amount > 0` (BR-12) | `Payment` constructor (409) |
| 16 | `context GameImageService::setImage(gameId, file) pre validImage: file.size <= 3MB and file.contentType in {png, jpeg, webp, gif}` | `GameImageService.setImage()` (400) + `spring.servlet.multipart.max-file-size` |
